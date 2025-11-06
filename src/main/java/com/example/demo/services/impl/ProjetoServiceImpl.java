package com.example.demo.services.impl;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.domain.graphql.inputs.StatusProjetoInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.specifications.ProjetoSpecification;
import com.example.demo.services.CalculoTempoRestanteService;
import com.example.demo.services.ProjetoService;
import com.example.demo.services.ProjetoStatusService;
import com.example.demo.utils.CalcularDiasAtrasoProjeto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ProjetoStatusService projetoStatusService;
    private final CalculoTempoRestanteService calculoTempoRestanteService;
    private final ResponsavelRepository responsavelRepository;
    private final PageMapper pageMapper;
    private static final String PROJETO_NAO_ENCONTRADO = "Projeto com ID %d não encontrado.";

    @Override
    public Paginacao<Projeto> buscarTodosProjetos(ProjetoFiltro filtro, PaginacaoInput paginacao) {
        Pageable pageable = PageRequest.of(paginacao.numero(), paginacao.tamanho());
        Specification<Projeto> spec = ProjetoSpecification.comFiltros(filtro);
        Page<Projeto> page = projetoRepository.findAll(spec, pageable);
        page.getContent().forEach(projeto -> {
            projeto.setPercentualTempoRestante(calculoTempoRestanteService.calcular(projeto));
            setDiasAtraso(projeto);
        });
        return pageMapper.toPaginacao(page);
    }



    @Override
    public Projeto buscarProjeto(Long id) {

        var projeto =  projetoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));

        projeto.setPercentualTempoRestante(calculoTempoRestanteService.calcular(projeto));
        setDiasAtraso(projeto);

        return projeto;
    }

    @Override
    public Projeto criarProjeto(ProjetoInput projeto) {
        Set<Responsavel> responsaveis = new HashSet<>(responsavelRepository.findAllById(projeto.getResponsaveisIds()));

        Projeto projetoEntity = Projeto.builder()
                .nome(projeto.getNome())
                .status(projeto.getStatus())
                .responsaveis(responsaveis)
                .build();
        
        return projetoRepository.save(projetoEntity);
    }

    @Override
    public Projeto atualizarProjeto(Long id, ProjetoInput projeto) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
                
        if (nonNull(projeto.getNome())) {
            projetoExistente.setNome(projeto.getNome());
        }
        
        if (nonNull(projeto.getResponsaveisIds()) && !projeto.getResponsaveisIds().isEmpty()) {
            Set<Responsavel> responsaveis = new HashSet<>(responsavelRepository.findAllById(projeto.getResponsaveisIds()));
            projetoExistente.setResponsaveis(responsaveis);
        }

        projetoRepository.saveAndFlush(projetoExistente);
        
        // Alterar status com regras específicas
        if (nonNull(projeto.getStatus())) {
            projetoExistente = projetoStatusService.alterarStatus(id, StatusProjetoInput.builder().novoStatus(projeto.getStatus()).build());
        }
        
        return projetoExistente;
    }

    @Override
    public void deletarProjeto(Long id) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
        
        projetoRepository.delete(projetoExistente);
    }

    private void setDiasAtraso(Projeto projeto) {
        long diasAtraso = CalcularDiasAtrasoProjeto.calcularDiasAtrasoProjeto(projeto.getDataPrevisaoTermino(),
                nonNull(projeto.getDataTerminoRealizado()) ? projeto.getDataTerminoRealizado() : LocalDateTime.now());

        projeto.setDiasAtraso(diasAtraso);
    }
    
}
