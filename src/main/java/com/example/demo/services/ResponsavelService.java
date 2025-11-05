package com.example.demo.services;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ResponsavelFiltro;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;
import com.example.demo.domain.graphql.outputs.Paginacao;

public interface ResponsavelService {

    Paginacao<Responsavel> buscarTodosResponsaveis(ResponsavelFiltro filtro, PaginacaoInput paginacao);
    Responsavel buscarResponsavel(Long id);
    Responsavel criarResponsavel(ResponsavelInput responsavel);
    Responsavel atualizarResponsavel(Long id, ResponsavelInput responsavel);
    void deletarResponsavel(Long id);
}
