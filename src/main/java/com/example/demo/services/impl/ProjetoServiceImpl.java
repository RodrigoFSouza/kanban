package com.example.demo.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.services.ProjetoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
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
    public Projeto criarProjeto(Projeto projeto) {
        return projetoRepository.save(projeto);
    }

    @Override
    public void atualizarProjeto(Long id, Projeto projeto) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
                
        projetoExistente.setNome(projeto.getNome());
        projetoExistente.setStatus(projeto.getStatus());
        projetoExistente.setResponsaveis(projeto.getResponsaveis());
        projetoRepository.save(projetoExistente);        
    }

    @Override
    public void deletarProjeto(Long id) {
        Projeto projetoExistente = projetoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(PROJETO_NAO_ENCONTRADO, id)));
        
        projetoRepository.delete(projetoExistente);
    }
    
}
