package com.example.demo.repositories.specifications;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.nonNull;

@Slf4j
public class ProjetoSpecification {

    private ProjetoSpecification() {
        throw new IllegalStateException("Utility class");
    }

    public static Specification<Projeto> comFiltros(ProjetoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            adicionarFiltroNome(filtro, root, cb, predicates);
            adicionarFiltroStatus(filtro, root, cb, predicates);
            adicionarFiltroResponsaveis(filtro, root, cb, predicates);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void adicionarFiltroNome(
            ProjetoFiltro filtro,
            Root<Projeto> root,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        Optional.ofNullable(filtro)
                .map(ProjetoFiltro::nome)
                .filter(nome -> !nome.isBlank())
                .ifPresent(nome ->
                        predicates.add(
                                cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%")
                        )
                );
    }

    private static void adicionarFiltroStatus(
            ProjetoFiltro filtro,
            Root<Projeto> root,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        Optional.ofNullable(filtro)
                .map(ProjetoFiltro::status)
                .filter(s -> !s.isBlank())
                .map(String::toUpperCase)
                .flatMap(ProjetoSpecification::parseStatusSafely)
                .ifPresent(status ->
                        predicates.add(cb.equal(root.get("status"), status))
                );
    }

    private static Optional<Status> parseStatusSafely(String status) {
        try {
            return Optional.of(Status.valueOf(status));
        } catch (IllegalArgumentException e) {
            log.warn("Status inválido fornecido no filtro: {}", status);
            return Optional.empty();
        }
    }

    private static void adicionarFiltroResponsaveis(
            ProjetoFiltro filtro,
            Root<Projeto> root,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        Optional.ofNullable(filtro)
                .map(ProjetoFiltro::responsaveisId)
                .filter(ids -> !ids.isEmpty())
                .ifPresent(ids -> {
                    Join<Projeto, Responsavel> join = root.join("responsaveis");
                    predicates.add(join.get("id").in(ids));
                });
    }
}
