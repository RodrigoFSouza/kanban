package com.example.demo.controller;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.services.ProjetoService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Validated
@Slf4j
public class ProjetoGraphqlController {

    private final ProjetoService projetoService;    

    @QueryMapping
    public List<Projeto> listarProjetos() {
        log.info("Listando todos os projetos...");
        return projetoService.buscarTodosProjetos();
    }

    @QueryMapping
    public Projeto buscarProjetoPorId(@Argument Long id) {
        log.info("Buscando projeto com id: {}", id);
        return projetoService.buscarProjeto(id);
    }

    @MutationMapping
    public Projeto criarProjeto(@Argument ProjetoInput input) {
        log.info("Criando novo projeto: {}", input.getNome());
        return projetoService.criarProjeto(input);
    }

    @MutationMapping
    public Projeto atualizarProjeto(@Argument Long id, @Argument ProjetoInput input) {
        log.info("Atualizando projeto ID {} -> {}", id, input.getNome());
        return projetoService.atualizarProjeto(id, input);
    }

    @MutationMapping
    public void deletarProjeto(@Argument Long id) {
        log.info("Deletando projeto ID {}", id);
        projetoService.deletarProjeto(id);        
    }
}