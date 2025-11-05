package com.example.demo.services;

import com.example.demo.utils.ResponsavelTestCreate;
import com.example.demo.utils.SecretariaTestCreate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ResponsavelFiltro;
import com.example.demo.domain.graphql.inputs.ResponsavelInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.impl.ResponsavelServiceImpl;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResponsavelServiceTest {

    @Mock
    private ResponsavelRepository responsavelRepository;

    @Mock
    private SecretariaRepository secretariaRepository;

    @Mock
    private PageMapper pageMapper;

    @InjectMocks
    private ResponsavelServiceImpl responsavelService;

    private Responsavel responsavel;
    private Secretaria secretaria;
    private ResponsavelInput responsavelInput;
    private PaginacaoInput paginacaoInput;
    private ResponsavelFiltro filtro;

    @BeforeEach
    void setUp() {
        secretaria = SecretariaTestCreate.newSecretaria();
        responsavel = ResponsavelTestCreate.newResponsavel();
        responsavel.setSecretaria(secretaria);

        responsavelInput = new ResponsavelInput();
        responsavelInput.setNome("João Silva");
        responsavelInput.setEmail("joao.silva@gov.br");
        responsavelInput.setCargo("Gerente de Projetos");
        responsavelInput.setSecretariaId(1L);

        paginacaoInput = new PaginacaoInput(0, 10);
        filtro = new ResponsavelFiltro(null, null, null);
    }

    @Test
    void buscarTodosResponsaveis() {
        Page<Responsavel> page = new PageImpl<>(Arrays.asList(responsavel));
        Paginacao<Responsavel> paginacao = new Paginacao<>(Arrays.asList(responsavel), 1L, 1);

        when(responsavelRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(pageMapper.toPaginacao(page)).thenReturn(paginacao);

        Paginacao<Responsavel> resultado = responsavelService.buscarTodosResponsaveis(filtro, paginacaoInput);

        assertNotNull(resultado);
        assertEquals(1, resultado.conteudo().size());
        assertEquals(responsavel.getNome(), resultado.conteudo().get(0).getNome());
        verify(responsavelRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
        verify(pageMapper, times(1)).toPaginacao(page);
    }

    @Test
    void buscarResponsavel() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.of(responsavel));

        Responsavel resultado = responsavelService.buscarResponsavel(1L);

        assertNotNull(resultado);
        assertEquals(responsavel.getId(), resultado.getId());
        assertEquals(responsavel.getNome(), resultado.getNome());
        assertEquals(responsavel.getEmail(), resultado.getEmail());
        assertEquals(responsavel.getCargo(), resultado.getCargo());
        verify(responsavelRepository, times(1)).findById(1L);
    }

    @Test
    void buscarResponsavelNaoEncontrado() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> responsavelService.buscarResponsavel(1L)
        );

        assertEquals("Responsável não encontrado", exception.getMessage());
        verify(responsavelRepository, times(1)).findById(1L);
    }

    @Test
    void criarResponsavel() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.of(secretaria));
        when(responsavelRepository.save(any(Responsavel.class))).thenReturn(responsavel);

        Responsavel resultado = responsavelService.criarResponsavel(responsavelInput);

        assertNotNull(resultado);
        assertEquals(responsavel.getNome(), resultado.getNome());
        assertEquals(responsavel.getEmail(), resultado.getEmail());
        assertEquals(responsavel.getCargo(), resultado.getCargo());
        verify(secretariaRepository, times(1)).findById(1L);
        verify(responsavelRepository, times(1)).save(any(Responsavel.class));
    }

    @Test
    void criarResponsavelComSecretariaNaoEncontrada() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> responsavelService.criarResponsavel(responsavelInput)
        );

        assertEquals("Secretaria não encontrada", exception.getMessage());
        verify(secretariaRepository, times(1)).findById(1L);
        verify(responsavelRepository, never()).save(any());
    }

    @Test
    void atualizarResponsavel() {
        ResponsavelInput inputAtualizado = new ResponsavelInput();
        inputAtualizado.setNome("Maria Santos");
        inputAtualizado.setEmail("maria.santos@gov.br");
        inputAtualizado.setCargo("Coordenadora");
        inputAtualizado.setSecretariaId(1L);

        Responsavel responsavelAtualizado = Responsavel.builder()
                .id(1L)
                .nome("Maria Santos")
                .email("maria.santos@gov.br")
                .cargo("Coordenadora")
                .secretaria(secretaria)
                .build();

        when(responsavelRepository.findById(1L)).thenReturn(Optional.of(responsavel));
        when(secretariaRepository.findById(1L)).thenReturn(Optional.of(secretaria));
        when(responsavelRepository.save(any(Responsavel.class))).thenReturn(responsavelAtualizado);

        Responsavel resultado = responsavelService.atualizarResponsavel(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals("Maria Santos", resultado.getNome());
        assertEquals("maria.santos@gov.br", resultado.getEmail());
        assertEquals("Coordenadora", resultado.getCargo());
        verify(responsavelRepository, times(1)).findById(1L);
        verify(secretariaRepository, times(1)).findById(1L);
        verify(responsavelRepository, times(1)).save(any(Responsavel.class));
    }

    @Test
    void atualizarResponsavelNaoEncontrado() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> responsavelService.atualizarResponsavel(1L, responsavelInput)
        );

        assertEquals("Responsável não encontrado", exception.getMessage());
        verify(responsavelRepository, times(1)).findById(1L);
        verify(secretariaRepository, never()).findById(any());
        verify(responsavelRepository, never()).save(any());
    }

    @Test
    void atualizarResponsavelComSecretariaNaoEncontrada() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.of(responsavel));
        when(secretariaRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> responsavelService.atualizarResponsavel(1L, responsavelInput)
        );

        assertEquals("Secretaria não encontrada", exception.getMessage());
        verify(responsavelRepository, times(1)).findById(1L);
        verify(secretariaRepository, times(1)).findById(1L);
        verify(responsavelRepository, never()).save(any());
    }

    @Test
    void deletarResponsavel() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.of(responsavel));
        doNothing().when(responsavelRepository).delete(responsavel);

        assertDoesNotThrow(() -> responsavelService.deletarResponsavel(1L));

        verify(responsavelRepository, times(1)).findById(1L);
        verify(responsavelRepository, times(1)).delete(responsavel);
    }

    @Test
    void deletarResponsavelNaoEncontrado() {
        when(responsavelRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> responsavelService.deletarResponsavel(1L)
        );

        assertEquals("Responsável não encontrado", exception.getMessage());
        verify(responsavelRepository, times(1)).findById(1L);
        verify(responsavelRepository, never()).delete((Responsavel) any());
    }
}
