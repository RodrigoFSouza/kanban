package com.example.demo.controller;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;
import com.example.demo.services.ResponsavelService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Validated
@Slf4j
public class ResponsavelGraphqlController {

    private final ResponsavelService responsavelService;

    @QueryMapping
    public List<Responsavel> listarResponsaveis() {
        log.info("Listando todos os responsáveis...");
        return responsavelService.buscarTodosResponsaveis();
    }

    @QueryMapping
    public Responsavel buscarResponsavelPorId(@Argument Long id) {
        log.info("Buscando responsável com id: {}", id);
        return responsavelService.buscarResponsavel(id);
    }

    @MutationMapping
    public Responsavel criarResponsavel(@Argument ResponsavelInput input) {
        log.info("Criando responsável: {}", input.getNome());
        return responsavelService.criarResponsavel(input);
    }

    @MutationMapping
    public Responsavel atualizarResponsavel(@Argument Long id, @Argument ResponsavelInput input) {
        log.info("Atualizando responsável ID {} -> {}", id, input.getNome());
        return responsavelService.atualizarResponsavel(id, input);
    }

    @MutationMapping
    public Boolean deletarResponsavel(@Argument Long id) {
        log.info("Deletando responsável ID {}", id);
        responsavelService.deletarResponsavel(id);
        return true;
    }
}
