package com.example.demo.repositories.specifications;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.graphql.inputs.SecretariaFiltro;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.nonNull;

public class SecretariaSpecification {

    private SecretariaSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Secretaria> comFiltros(SecretariaFiltro filtro) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (nonNull(filtro)) {
                if (nonNull(filtro.nome()) && !filtro.nome().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("nome")),
                            "%" + filtro.nome().toLowerCase() + "%"
                    ));
                }

                if (nonNull(filtro.email()) && !filtro.email().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("email")),
                            "%" + filtro.email().toLowerCase() + "%"
                    ));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
