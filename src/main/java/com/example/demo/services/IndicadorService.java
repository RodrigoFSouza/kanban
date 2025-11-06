package com.example.demo.services;

import com.example.demo.domain.graphql.outputs.MediaDiasAtrasoOutput;
import com.example.demo.domain.graphql.outputs.ProjetosPorSecretariaOutput;
import com.example.demo.domain.graphql.outputs.QuantidadeProjetosPorStatusOutput;
import com.example.demo.domain.graphql.outputs.ResumoGeralOutput;

import java.util.List;

public interface IndicadorService {

    List<MediaDiasAtrasoOutput> getMediaDiasAtrasoPorStatus();

    List<QuantidadeProjetosPorStatusOutput> getQuantidadeProjetosPorStatus();

    List<ProjetosPorSecretariaOutput> getProjetosPorSecretaria();

    ResumoGeralOutput getResumoGeral();
}
