package com.example.demo.domain.graphql.inputs;

import com.example.demo.domain.constants.Status;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatusProjetoInput {
    @NotNull(message = "O novo status deve ser informado")
    private Status novoStatus;
}