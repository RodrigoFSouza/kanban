package com.example.demo.utils;

import com.example.demo.domain.entities.Secretaria;

public class SecretariaTestCreate {

    public static Secretaria newSecretaria() {
        return Secretaria.builder()
                .id(1L)
                .nome("Secretaria de Educação")
                .email("educacao@gov.br")
                .build();
    }
}
