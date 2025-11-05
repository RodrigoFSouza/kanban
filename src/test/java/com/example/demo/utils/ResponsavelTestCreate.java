package com.example.demo.utils;

import com.example.demo.domain.entities.Responsavel;

public class ResponsavelTestCreate {

    public static Responsavel newResponsavel() {
        return Responsavel.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao.silva@gov.br")
                .cargo("Gerente de Projetos")
                .build();
    }
}
