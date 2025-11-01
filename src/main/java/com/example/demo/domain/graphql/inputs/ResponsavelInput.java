package com.example.demo.domain.graphql.inputs;

import lombok.Data;

@Data
public class ResponsavelInput {
    private String nome;
    private String email;
    private String cargo;
    private Long secretariaId;
}