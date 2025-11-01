package com.example.demo.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.ResponsavelService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResponsavelServiceImpl implements ResponsavelService {

    private static final String RESPONSAVEL_NAO_ENCONTRADO = "Responsável não encontrado";
    private static final String SECRETARIA_NAO_ENCONTRADA = "Secretaria não encontrada";

    private final ResponsavelRepository responsavelRepository;
    private final SecretariaRepository secretariaRepository;
    

    @Override
    public List<Responsavel> buscarTodosResponsaveis() {
        return responsavelRepository.findAll();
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
