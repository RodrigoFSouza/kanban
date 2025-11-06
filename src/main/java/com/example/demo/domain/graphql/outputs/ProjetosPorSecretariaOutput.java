package com.example.demo.domain.graphql.outputs;

public record ProjetosPorSecretariaOutput(
        Long secretariaId,
        String secretariaNome,
        Long quantidade
) {
}
