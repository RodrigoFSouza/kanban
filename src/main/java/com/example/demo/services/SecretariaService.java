package com.example.demo.services;

import java.util.List;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.graphql.inputs.SecretariaInput;

public interface SecretariaService {
    List<Secretaria> buscarTodasSecretarias();
    Secretaria buscarSecretaria(Long id);
    Secretaria criarSecretaria(SecretariaInput secretaria);
    Secretaria atualizarSecretaria(Long id, SecretariaInput secretaria);
    void deletarSecretaria(Long id);
}
