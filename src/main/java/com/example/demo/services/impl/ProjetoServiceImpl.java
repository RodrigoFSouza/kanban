package com.example.demo.services.impl;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.specifications.ProjetoSpecification;
import com.example.demo.services.ProjetoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final PageMapper pageMapper;
    private static final String PROJETO_NAO_ENCONTRADO = "Projeto com ID %d não encontrado.";

    @Override
    public Paginacao<Projeto> buscarTodosProjetos(ProjetoFiltro filtro, PaginacaoInput paginacao) {
        Pageable pageable = PageRequest.of(paginacao.numero(), paginacao.tamanho());
        Specification<Projeto> spec = ProjetoSpecification.comFiltros(filtro);
        Page<Projeto> page = projetoRepository.findAll(spec, pageable);
        return pageMapper.toPaginacao(page);
    }

    @Override
    public Projeto buscarProjeto(Long id) {
        return projetoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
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
                
        // Atualizar nome
        if (projeto.getNome() != null) {
            projetoExistente.setNome(projeto.getNome());
        }
        
        // Atualizar responsáveis se fornecidos
        if (projeto.getResponsaveisIds() != null && !projeto.getResponsaveisIds().isEmpty()) {
            Set<Responsavel> responsaveis = new HashSet<>(responsavelRepository.findAllById(projeto.getResponsaveisIds()));
            projetoExistente.setResponsaveis(responsaveis);
        }
        
        // Aplicar regras de negócio baseadas no status
        if (projeto.getStatus() != null) {
            switch (projeto.getStatus()) {
                case ANDAMENTO:
                    aplicarRegrasStatusAndamento(projetoExistente, projeto);
                    break;
                case CONCLUIDO:
                    projetoExistente.setStatus(Status.CONCLUIDO);
                    projetoExistente.setDataTerminoRealizado(LocalDateTime.now());
                    break;
                case INICIAR:
                    projetoExistente.setStatus(Status.INICIAR);
                    break;
                case ATRASADO:
                    aplicarRegrasStatusAtrasado(projetoExistente);
                    break;
                default:
                    break;
            }
        }
        
        return projetoRepository.save(projetoExistente);        
    }
    
    private void aplicarRegrasStatusAndamento(Projeto projeto, ProjetoInput input) {
        LocalDateTime agora = LocalDateTime.now();
        
        // Validar e definir data de início previsto (obrigatória)
        if (input.getDataInicioPrevisto() == null || input.getDataInicioPrevisto().trim().isEmpty()) {
            throw new IllegalArgumentException("Data de início previsto é obrigatória para status ANDAMENTO");
        }
        
        LocalDateTime dataInicioPrevisto = LocalDateTime.parse(input.getDataInicioPrevisto());
        projeto.setDataInicioPrevisto(dataInicioPrevisto);
        
        // Validar e definir data de término previsto (deve ser maior que hoje)
        if (input.getDataTerminoPrevisto() == null || input.getDataTerminoPrevisto().trim().isEmpty()) {
            throw new IllegalArgumentException("Data de término previsto é obrigatória para status ANDAMENTO");
        }
        
        LocalDateTime dataTerminoPrevisto = LocalDateTime.parse(input.getDataTerminoPrevisto());
        if (!dataTerminoPrevisto.isAfter(agora)) {
            throw new IllegalArgumentException("Data de término previsto deve ser maior que a data atual");
        }
        projeto.setDataPrevisaoTermino(dataTerminoPrevisto);
        
        // Garantir que data de término realizado esteja vazia
        projeto.setDataTerminoRealizado(null);
        
        // Definir status como ANDAMENTO
        projeto.setStatus(Status.ANDAMENTO);
    }
    
    private void aplicarRegrasStatusAtrasado(Projeto projeto) {
        LocalDateTime agora = LocalDateTime.now();
        
        // Validar se o projeto deve estar com status ATRASADO
        boolean inicioAtrasado = projeto.getDataInicioPrevisto() != null 
            && projeto.getDataInicioPrevisto().isBefore(agora) 
            && projeto.getDataInicioRealizado() == null;
            
        boolean terminoAtrasado = projeto.getDataPrevisaoTermino() != null 
            && projeto.getDataPrevisaoTermino().isBefore(agora) 
            && projeto.getDataTerminoRealizado() == null;
        
        if (inicioAtrasado || terminoAtrasado) {
            projeto.setStatus(Status.ATRASADO);
        } else {
            throw new IllegalArgumentException("Projeto não atende aos critérios para status ATRASADO. " +
                "Deve ter início previsto menor que hoje com início realizado vazio, " +
                "ou término previsto menor que hoje com término realizado vazio.");
        }
    }

    @Override
    public void deletarProjeto(Long id) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
        
        projetoRepository.delete(projetoExistente);
    }
    
}
