package com.example.demo.repositories.specifications;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ResponsavelFiltro;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.nonNull;

public class ResponsavelSpecification {

    private ResponsavelSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Responsavel> comFiltros(ResponsavelFiltro filtro) {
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

                if (nonNull(filtro.cargo()) && !filtro.cargo().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("cargo")),
                            "%" + filtro.cargo().toLowerCase() + "%"
                    ));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
