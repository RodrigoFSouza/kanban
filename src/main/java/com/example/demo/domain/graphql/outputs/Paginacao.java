package com.example.demo.domain.graphql.outputs;

import java.util.List;

public record Paginacao<T>(List<T> conteudo, long totalElementos, int totalPaginas) {
}
