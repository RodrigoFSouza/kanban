package com.example.demo.services;


import java.util.List;

import com.example.demo.domain.entities.Projeto;

public interface ProjetoService {        
    List<Projeto> buscarTodosProjetos();
    Projeto buscarProjeto(Long id);
    Projeto criarProjeto(Projeto projeto);
    void atualizarProjeto(Long id, Projeto projeto);
    void deletarProjeto(Long id);    
}
