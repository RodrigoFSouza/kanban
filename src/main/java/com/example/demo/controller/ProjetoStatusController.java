package com.example.demo.controller;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.StatusProjetoInput;
import com.example.demo.services.ProjetoStatusService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProjetoStatusController {

    private final ProjetoStatusService projetoStatusService;

    @MutationMapping
    public Projeto alterarStatusProjeto(@Argument Long id, @Argument StatusProjetoInput novoStatus) {
        return projetoStatusService.alterarStatus(id, novoStatus);
    }
}
