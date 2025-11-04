package com.example.demo.services;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.StatusProjetoInput;

public interface ProjetoStatusService {
    Projeto alterarStatus(Long projetoId, StatusProjetoInput novoStatus);
}
