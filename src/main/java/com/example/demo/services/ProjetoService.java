package com.example.demo.services;


import java.util.List;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.ProjetoInput;

public interface ProjetoService {        
    List<Projeto> buscarTodosProjetos();
    Projeto buscarProjeto(Long id);
    Projeto criarProjeto(ProjetoInput projeto);
    Projeto atualizarProjeto(Long id, ProjetoInput projeto);
    void deletarProjeto(Long id);    
}
