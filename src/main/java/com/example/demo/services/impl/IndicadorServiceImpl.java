package com.example.demo.services.impl;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.outputs.MediaDiasAtrasoOutput;
import com.example.demo.domain.graphql.outputs.ProjetosPorSecretariaOutput;
import com.example.demo.domain.graphql.outputs.QuantidadeProjetosPorStatusOutput;
import com.example.demo.domain.graphql.outputs.ResumoGeralOutput;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.IndicadorService;
import com.example.demo.utils.CalcularDiasAtrasoProjeto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class IndicadorServiceImpl implements IndicadorService {

    private final ProjetoRepository projetoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final SecretariaRepository secretariaRepository;

    @Override
    public List<MediaDiasAtrasoOutput> getMediaDiasAtrasoPorStatus() {
        return projetoRepository.findAll()
                .stream()
                .filter(p -> p.getDataPrevisaoTermino() != null) // evita null
                .collect(Collectors.groupingBy(
                        Projeto::getStatus,
                        Collectors.averagingLong(this::calcularDiasAtraso)
                ))
                .entrySet()
                .stream()
                .map(e -> new MediaDiasAtrasoOutput(e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public List<QuantidadeProjetosPorStatusOutput> getQuantidadeProjetosPorStatus() {
        return projetoRepository.findQuantidadeProjetosPorStatus()
                .stream()
                .map(projection -> new QuantidadeProjetosPorStatusOutput(
                        projection.getStatus(),
                        projection.getQuantidade()
                ))
                .toList();
    }

    @Override
    public List<ProjetosPorSecretariaOutput> getProjetosPorSecretaria() {
        return projetoRepository.findProjetosPorSecretaria()
                .stream()
                .map(projection -> new ProjetosPorSecretariaOutput(
                        projection.getSecretariaId(),
                        projection.getSecretariaNome(),
                        projection.getQuantidade()
                ))
                .toList();
    }

    @Override
    public ResumoGeralOutput getResumoGeral() {
        Long totalProjetos = projetoRepository.count();
        Long totalResponsaveis = responsavelRepository.count();
        Long totalSecretarias = secretariaRepository.count();
        Long totalProjetosAtrasados = projetoRepository.countByStatus(Status.ATRASADO);
        Long totalProjetosConcluidos = projetoRepository.countByStatus(Status.CONCLUIDO);
        Double progressoMedio = findProgressoMedio();

        return new ResumoGeralOutput(
                totalProjetos,
                totalResponsaveis,
                totalSecretarias,
                totalProjetosAtrasados,
                totalProjetosConcluidos,
                nonNull(progressoMedio) ? progressoMedio : 0.0
        );
    }

    public Double findProgressoMedio() {
        List<Projeto> projetos = projetoRepository.findAll();
        return projetos.stream()
                .filter(IndicadorServiceImpl::temDataInicioPrevistoEDataPrevisaoTermino)
                .mapToDouble(p -> {
                    long diasTotais = ChronoUnit.DAYS.between(p.getDataInicioPrevisto(), p.getDataPrevisaoTermino());
                    long diasPassados = ChronoUnit.DAYS.between(p.getDataInicioPrevisto(), LocalDate.now());
                    double percentual = 100 - ((double) diasPassados / diasTotais) * 100;
                    return Math.max(0, Math.min(100, percentual));
                })
                .average()
                .orElse(0.0);
    }

    private static boolean temDataInicioPrevistoEDataPrevisaoTermino(Projeto p) {
        return nonNull(p.getDataInicioPrevisto()) && nonNull(p.getDataPrevisaoTermino());
    }

    private long calcularDiasAtraso(Projeto projeto) {
        return CalcularDiasAtrasoProjeto.calcularDiasAtrasoProjeto(projeto.getDataPrevisaoTermino(),
                nonNull(projeto.getDataTerminoRealizado()) ? projeto.getDataTerminoRealizado() : LocalDateTime.now());
    }
}
