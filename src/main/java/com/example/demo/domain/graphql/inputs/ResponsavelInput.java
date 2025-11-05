package com.example.demo.domain.graphql.inputs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResponsavelInput {
    @NotBlank(message = "O nome deve ser informado")
    private String nome;

    @Email(message = "O email deve ser válido")
    @NotBlank(message = "O email deve ser informado")
    private String email;

    private String cargo;
    private Long secretariaId;
}