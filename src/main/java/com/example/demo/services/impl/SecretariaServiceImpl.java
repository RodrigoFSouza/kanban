package com.example.demo.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.SecretariaFiltro;
import com.example.demo.domain.graphql.inputs.SecretariaInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.repositories.specifications.SecretariaSpecification;
import com.example.demo.services.SecretariaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SecretariaServiceImpl implements SecretariaService {
    private static final String SECRETARIA_NAO_ENCONTRADA = "Secretaria não encontrada";

    private final SecretariaRepository secretariaRepository;
    private final PageMapper pageMapper;

    @Override
    public Paginacao<Secretaria> buscarTodasSecretarias(SecretariaFiltro filtro, PaginacaoInput paginacao) {
        Pageable pageable = PageRequest.of(paginacao.numero(), paginacao.tamanho());
        Specification<Secretaria> spec = SecretariaSpecification.comFiltros(filtro);
        Page<Secretaria> page = secretariaRepository.findAll(spec, pageable);
        return pageMapper.toPaginacao(page);
    }

    @Override
    public Secretaria buscarSecretaria(Long id) {
        return secretariaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(SECRETARIA_NAO_ENCONTRADA));
    }

    @Override
    public Secretaria criarSecretaria(SecretariaInput secretaria) {
        Secretaria novaSecretaria = Secretaria.builder()
            .nome(secretaria.getNome())
            .email(secretaria.getEmail())
            .build();
        return secretariaRepository.save(novaSecretaria);
    }

    @Override
    public Secretaria atualizarSecretaria(Long id, SecretariaInput secretaria) {
        Secretaria secretariaExistente = buscarSecretaria(id);
        secretariaExistente.setNome(secretaria.getNome());
        secretariaExistente.setEmail(secretaria.getEmail());
        return secretariaRepository.save(secretariaExistente);
    }

    @Override
    public void deletarSecretaria(Long id) {
        Secretaria secretariaExistente = buscarSecretaria(id);
        secretariaRepository.delete(secretariaExistente);
    }
    
}
