package com.example.demo.services;

import java.util.List;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;

public interface ResponsavelService {

    List<Responsavel> buscarTodosResponsaveis();
    Responsavel buscarResponsavel(Long id);
    Responsavel criarResponsavel(ResponsavelInput responsavel);
    Responsavel atualizarResponsavel(Long id, ResponsavelInput responsavel);
    void deletarResponsavel(Long id);
}
