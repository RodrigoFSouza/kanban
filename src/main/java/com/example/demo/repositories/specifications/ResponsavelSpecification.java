package com.example.demo.repositories.specifications;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ResponsavelFiltro;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ResponsavelSpecification {

    public static Specification<Responsavel> comFiltros(ResponsavelFiltro filtro) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro != null) {
                if (filtro.nome() != null && !filtro.nome().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("nome")),
                            "%" + filtro.nome().toLowerCase() + "%"
                    ));
                }

                if (filtro.email() != null && !filtro.email().isBlank()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("email")),
                            "%" + filtro.email().toLowerCase() + "%"
                    ));
                }

                if (filtro.cargo() != null && !filtro.cargo().isBlank()) {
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
