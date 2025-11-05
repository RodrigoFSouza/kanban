package com.example.demo.domain.graphql.inputs;

import java.util.List;

import com.example.demo.domain.constants.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProjetoInput {
    @NotBlank(message = "O nome deve ser informado")
    private String nome;

    @NotNull(message = "O status deve ser informado")
    private Status status;

    private List<Long> responsaveisIds;
    private String dataInicioPrevisto;
    private String dataTerminoPrevisto;
    private String dataInicioRealizado;
    private String dataTerminoRealizado;
}