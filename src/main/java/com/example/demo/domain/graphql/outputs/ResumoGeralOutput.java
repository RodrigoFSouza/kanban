package com.example.demo.domain.graphql.outputs;

public record ResumoGeralOutput(
        Long totalProjetos,
        Long totalResponsaveis,
        Long totalSecretarias,
        Long totalProjetosAtrasados,
        Long totalProjetosConcluidos,
        Double progressoMedio
) {
}
