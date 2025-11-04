package com.example.demo.domain.graphql.inputs;

import com.example.demo.domain.constants.Status;

import lombok.Data;

@Data
public class StatusProjetoInput {
    private Status novoStatus;
}