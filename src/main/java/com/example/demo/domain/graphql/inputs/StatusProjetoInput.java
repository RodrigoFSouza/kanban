package com.example.demo.domain.graphql.inputs;

import com.example.demo.domain.constants.Status;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusProjetoInput {
    @NotNull(message = "O novo status deve ser informado")
    private Status novoStatus;
}