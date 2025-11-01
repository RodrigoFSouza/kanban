package com.example.demo.domain.graphql.inputs;

import java.util.List;

import com.example.demo.domain.constants.Status;

import lombok.Data;

@Data
public class ProjetoInput {
    private String nome;
    private Status status;
    private List<Long> responsaveisIds;
    private String dataInicioPrevisto;
    private String dataTerminoPrevisto;
    private String dataInicioRealizado;
    private String dataTerminoRealizado;
}