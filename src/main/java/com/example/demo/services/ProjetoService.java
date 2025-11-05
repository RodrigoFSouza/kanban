package com.example.demo.services;


import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.domain.graphql.outputs.Paginacao;

public interface ProjetoService {
    Paginacao<Projeto> buscarTodosProjetos(ProjetoFiltro filtro, PaginacaoInput paginacao);
    Projeto buscarProjeto(Long id);
    Projeto criarProjeto(ProjetoInput projeto);
    Projeto atualizarProjeto(Long id, ProjetoInput projeto);
    void deletarProjeto(Long id);
}
