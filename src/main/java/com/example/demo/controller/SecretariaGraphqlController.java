package com.example.demo.controller;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.graphql.inputs.SecretariaInput;
import com.example.demo.services.SecretariaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Validated
@Slf4j
public class SecretariaGraphqlController {
      private final SecretariaService secretariaService;

    @QueryMapping
    public List<Secretaria> listarSecretarias() {
        log.info("Listando todas as secretarias...");
        return secretariaService.buscarTodasSecretarias();
    }

    @QueryMapping
    public Secretaria buscarSecretariaPorId(@Argument Long id) {
        log.info("Buscando secretaria com id: {}", id);
        return secretariaService.buscarSecretaria(id);
    }

    @MutationMapping
    public Secretaria criarSecretaria(@Argument SecretariaInput input) {
        log.info("Criando secretaria: {}", input.getNome());
        return secretariaService.criarSecretaria(input);
    }

    @MutationMapping
    public Secretaria atualizarSecretaria(@Argument Long id, @Argument SecretariaInput input) {
        log.info("Atualizando secretaria ID {} -> {}", id, input.getNome());
        return secretariaService.atualizarSecretaria(id, input);
    }

    @MutationMapping
    public void deletarSecretaria(@Argument Long id) {
        log.info("Deletando secretaria ID {}", id);
        secretariaService.deletarSecretaria(id);
    }
}
