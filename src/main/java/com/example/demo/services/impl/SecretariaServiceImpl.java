package com.example.demo.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.SecretariaInput;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.SecretariaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SecretariaServiceImpl implements SecretariaService {
    private static final String SECRETARIA_NAO_ENCONTRADA = "Secretaria não encontrada";
    
    private final SecretariaRepository secretariaRepository;

    @Override
    public List<Secretaria> buscarTodasSecretarias() {
        return secretariaRepository.findAll();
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
