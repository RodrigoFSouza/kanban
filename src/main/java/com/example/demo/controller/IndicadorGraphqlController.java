package com.example.demo.controller;

import com.example.demo.domain.graphql.outputs.MediaDiasAtrasoOutput;
import com.example.demo.domain.graphql.outputs.ProjetosPorSecretariaOutput;
import com.example.demo.domain.graphql.outputs.QuantidadeProjetosPorStatusOutput;
import com.example.demo.domain.graphql.outputs.ResumoGeralOutput;
import com.example.demo.services.IndicadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class IndicadorGraphqlController {

    private final IndicadorService indicadorService;

    @QueryMapping
    public List<MediaDiasAtrasoOutput> mediaDiasAtrasoPorStatus() {
        return indicadorService.getMediaDiasAtrasoPorStatus();
    }

    @QueryMapping
    public List<QuantidadeProjetosPorStatusOutput> quantidadeProjetosPorStatus() {
        return indicadorService.getQuantidadeProjetosPorStatus();
    }

    @QueryMapping
    public List<ProjetosPorSecretariaOutput> projetosPorSecretaria() {
        return indicadorService.getProjetosPorSecretaria();
    }

    @QueryMapping
    public ResumoGeralOutput resumoGeral() {
        return indicadorService.getResumoGeral();
    }
}
