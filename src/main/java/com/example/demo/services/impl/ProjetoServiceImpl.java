package com.example.demo.services.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.services.ProjetoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ResponsavelRepository responsavelRepository;
    private static final String PROJETO_NAO_ENCONTRADO = "Projeto com ID %d não encontrado.";

    @Override
    public List<Projeto> buscarTodosProjetos() {
        return projetoRepository.findAll();
    }

    @Override
    public Projeto buscarProjeto(Long id) {
        return projetoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
    }

    @Override
    public Projeto criarProjeto(ProjetoInput projeto) {
        Set<Responsavel> responsaveis = new HashSet<>(responsavelRepository.findAllById(projeto.getResponsaveisIds()));

        Projeto projetoEntity = Projeto.builder()
                .nome(projeto.getNome())
                .status(projeto.getStatus())
                .responsaveis(responsaveis)
                .build();
        
        return projetoRepository.save(projetoEntity);
    }

    @Override
    public Projeto atualizarProjeto(Long id, ProjetoInput projeto) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
                
        projetoExistente.setNome(projeto.getNome());
        projetoExistente.setStatus(projeto.getStatus());
        Set<Responsavel> responsaveis = new HashSet<>(responsavelRepository.findAllById(projeto.getResponsaveisIds()));
        projetoExistente.setResponsaveis(responsaveis);
        return projetoRepository.save(projetoExistente);        
    }

    @Override
    public void deletarProjeto(Long id) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
        
        projetoRepository.delete(projetoExistente);
    }
    
}
