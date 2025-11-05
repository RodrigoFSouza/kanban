package com.example.demo.services;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.SecretariaFiltro;
import com.example.demo.domain.graphql.inputs.SecretariaInput;
import com.example.demo.domain.graphql.outputs.Paginacao;

public interface SecretariaService {
    Paginacao<Secretaria> buscarTodasSecretarias(SecretariaFiltro filtro, PaginacaoInput paginacao);
    Secretaria buscarSecretaria(Long id);
    Secretaria criarSecretaria(SecretariaInput secretaria);
    Secretaria atualizarSecretaria(Long id, SecretariaInput secretaria);
    void deletarSecretaria(Long id);
}
