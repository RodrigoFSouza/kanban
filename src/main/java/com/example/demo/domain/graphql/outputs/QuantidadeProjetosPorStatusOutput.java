package com.example.demo.domain.graphql.outputs;

import com.example.demo.domain.constants.Status;

public record QuantidadeProjetosPorStatusOutput(
        Status status,
        Long quantidade
) {
}
