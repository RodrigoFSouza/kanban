package com.example.demo.domain.graphql.inputs;

import java.util.List;

public record ProjetoFiltro(String nome, String status, List<Long> responsaveisId) {
}
