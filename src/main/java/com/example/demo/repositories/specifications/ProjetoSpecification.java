package com.example.demo.repositories.specifications;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProjetoSpecification {

    public static Specification<Projeto> comFiltros(ProjetoFiltro filtro) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro != null) {
                if (filtro.nome() != null && !filtro.nome().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("nome")),
                            "%" + filtro.nome().toLowerCase() + "%"
                    ));
                }

                if (filtro.status() != null && !filtro.status().isBlank()) {
                    try {
                        Status status = Status.valueOf(filtro.status().toUpperCase());
                        predicates.add(criteriaBuilder.equal(root.get("status"), status));
                    } catch (IllegalArgumentException e) {
                    }
                }

                if (filtro.responsaveisId() != null && !filtro.responsaveisId().isEmpty()) {
                    Join<Projeto, Responsavel> responsaveisJoin = root.join("responsaveis");
                    predicates.add(responsaveisJoin.get("id").in(filtro.responsaveisId()));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
