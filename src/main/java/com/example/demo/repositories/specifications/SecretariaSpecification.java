package com.example.demo.repositories.specifications;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.graphql.inputs.SecretariaFiltro;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class SecretariaSpecification {

    public static Specification<Secretaria> comFiltros(SecretariaFiltro filtro) {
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
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
