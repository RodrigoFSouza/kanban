package com.example.demo.services.impl;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.graphql.outputs.MediaDiasAtrasoOutput;
import com.example.demo.domain.graphql.outputs.ProjetosPorSecretariaOutput;
import com.example.demo.domain.graphql.outputs.QuantidadeProjetosPorStatusOutput;
import com.example.demo.domain.graphql.outputs.ResumoGeralOutput;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.IndicadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class IndicadorServiceImpl implements IndicadorService {

    private final ProjetoRepository projetoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final SecretariaRepository secretariaRepository;

    @Override
    public List<MediaDiasAtrasoOutput> getMediaDiasAtrasoPorStatus() {
        return projetoRepository.findMediaDiasAtrasoPorStatus()
                .stream()
                .map(projection -> new MediaDiasAtrasoOutput(
                        projection.getStatus(),
                        nonNull(projection.getMediaDiasAtraso()) ? projection.getMediaDiasAtraso() : 0.0
                ))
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
        Double progressoMedio = projetoRepository.findProgressoMedio();

        return new ResumoGeralOutput(
                totalProjetos,
                totalResponsaveis,
                totalSecretarias,
                totalProjetosAtrasados,
                totalProjetosConcluidos,
                nonNull(progressoMedio) ? progressoMedio : 0.0
        );
    }
}
