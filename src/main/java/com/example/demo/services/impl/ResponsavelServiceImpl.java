package com.example.demo.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ResponsavelFiltro;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.repositories.specifications.ResponsavelSpecification;
import com.example.demo.services.ResponsavelService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResponsavelServiceImpl implements ResponsavelService {

    private static final String RESPONSAVEL_NAO_ENCONTRADO = "Responsável não encontrado";
    private static final String SECRETARIA_NAO_ENCONTRADA = "Secretaria não encontrada";

    private final ResponsavelRepository responsavelRepository;
    private final SecretariaRepository secretariaRepository;
    private final PageMapper pageMapper;

    @Override
    public Paginacao<Responsavel> buscarTodosResponsaveis(ResponsavelFiltro filtro, PaginacaoInput paginacao) {
        Pageable pageable = PageRequest.of(paginacao.numero(), paginacao.tamanho());
        Specification<Responsavel> spec = ResponsavelSpecification.comFiltros(filtro);
        Page<Responsavel> page = responsavelRepository.findAll(spec, pageable);
        return pageMapper.toPaginacao(page);
    }

    @Override
    public Responsavel buscarResponsavel(Long id) {
        return responsavelRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(RESPONSAVEL_NAO_ENCONTRADO));
    
    }

    @Override
    public Responsavel criarResponsavel(ResponsavelInput responsavel) {
        Secretaria secretaria = secretariaRepository.findById(responsavel.getSecretariaId())
            .orElseThrow(() -> new EntityNotFoundException(SECRETARIA_NAO_ENCONTRADA));

        Responsavel novoResponsavel = Responsavel.builder()
            .nome(responsavel.getNome())
            .email(responsavel.getEmail())
            .cargo(responsavel.getCargo())
            .secretaria(secretaria)
            .build();
        return responsavelRepository.save(novoResponsavel);
    }

    @Override
    public Responsavel atualizarResponsavel(Long id, ResponsavelInput responsavel) {
        Responsavel responsavelExistente = buscarResponsavel(id);
        Secretaria secretaria = secretariaRepository.findById(responsavel.getSecretariaId())
            .orElseThrow(() -> new EntityNotFoundException(SECRETARIA_NAO_ENCONTRADA));

        responsavelExistente.setNome(responsavel.getNome());
        responsavelExistente.setEmail(responsavel.getEmail());
        responsavelExistente.setCargo(responsavel.getCargo());
        responsavelExistente.setSecretaria(secretaria);

        return responsavelRepository.save(responsavelExistente);
    }

    @Override
    public void deletarResponsavel(Long id) {
        Responsavel responsavelExistente = buscarResponsavel(id);
        responsavelRepository.delete(responsavelExistente);
    }

    
}
