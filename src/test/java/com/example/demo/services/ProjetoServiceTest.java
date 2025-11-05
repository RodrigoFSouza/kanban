package com.example.demo.services;

import com.example.demo.domain.graphql.inputs.StatusProjetoInput;
import com.example.demo.utils.ProjetoTestBuilder;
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

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.ProjetoFiltro;
import com.example.demo.domain.graphql.inputs.ProjetoInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.repositories.ResponsavelRepository;
import com.example.demo.services.impl.ProjetoServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private ProjetoStatusService projetoStatusService;

    @Mock
    private CalculoTempoRestanteService calculoTempoRestanteService;

    @Mock
    private ResponsavelRepository responsavelRepository;

    @Mock
    private PageMapper pageMapper;

    @InjectMocks
    private ProjetoServiceImpl projetoService;

    private Projeto projeto;
    private Responsavel responsavel;
    private Secretaria secretaria;
    private ProjetoInput projetoInput;
    private PaginacaoInput paginacaoInput;
    private StatusProjetoInput statusProjetoInput;
    private ProjetoFiltro filtro;
    private Set<Responsavel> responsaveis;

    @BeforeEach
    void setUp() {
        secretaria = SecretariaTestCreate.newSecretaria();
        responsavel = ResponsavelTestCreate.newResponsavel();
        responsavel.setSecretaria(secretaria);

        responsaveis = new HashSet<>();
        responsaveis.add(responsavel);

        projeto = ProjetoTestBuilder.builder().build().build();
        projeto.setId(1L);

        projetoInput = new ProjetoInput();
        projetoInput.setNome("Projeto Teste");
        projetoInput.setStatus(Status.INICIAR);
        projetoInput.setResponsaveisIds(Arrays.asList(1L));
        statusProjetoInput = statusProjetoInput.builder().novoStatus(Status.ANDAMENTO).build();

        paginacaoInput = new PaginacaoInput(0, 10);
        filtro = new ProjetoFiltro(null, null, null);
    }

    @Test
    void buscarTodosProjetos() {
        Page<Projeto> page = new PageImpl<>(Arrays.asList(projeto));
        Paginacao<Projeto> paginacao = new Paginacao<>(Arrays.asList(projeto), 1L, 1);

        when(projetoRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(pageMapper.toPaginacao(page)).thenReturn(paginacao);

        Paginacao<Projeto> resultado = projetoService.buscarTodosProjetos(filtro, paginacaoInput);

        assertNotNull(resultado);
        assertEquals(1, resultado.conteudo().size());
        assertEquals(projeto.getNome(), resultado.conteudo().get(0).getNome());
        verify(projetoRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
        verify(pageMapper, times(1)).toPaginacao(page);
    }

    @Test
    void buscarProjeto() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(calculoTempoRestanteService.calcular(projeto)).thenReturn(BigDecimal.valueOf(30.00));

        Projeto resultado = projetoService.buscarProjeto(1L);

        assertNotNull(resultado);
        assertEquals(projeto.getId(), resultado.getId());
        assertEquals(projeto.getNome(), resultado.getNome());
        assertEquals(projeto.getStatus(), resultado.getStatus());
        verify(projetoRepository, times(1)).findById(1L);
    }

    @Test
    void buscarProjetoNaoEncontrado() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> projetoService.buscarProjeto(1L)
        );

        assertEquals("Projeto com ID 1 não encontrado.", exception.getMessage());
        verify(projetoRepository, times(1)).findById(1L);
    }

    @Test
    void criarProjeto() {
        when(responsavelRepository.findAllById(Arrays.asList(1L))).thenReturn(Arrays.asList(responsavel));
        when(projetoRepository.save(any(Projeto.class))).thenReturn(projeto);

        Projeto resultado = projetoService.criarProjeto(projetoInput);

        assertNotNull(resultado);
        assertEquals(projeto.getNome(), resultado.getNome());
        assertEquals(projeto.getStatus(), resultado.getStatus());
        verify(responsavelRepository, times(1)).findAllById(Arrays.asList(1L));
        verify(projetoRepository, times(1)).save(any(Projeto.class));
    }

    @Test
    void atualizarProjetoNome() {
        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setNome("Projeto Atualizado");

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
    }

    @Test
    void atualizarProjetoResponsaveis() {
        Responsavel responsavel2 = Responsavel.builder()
                .id(2L)
                .nome("Maria Santos")
                .email("maria@gov.br")
                .cargo("Analista")
                .secretaria(secretaria)
                .build();

        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setResponsaveisIds(Arrays.asList(1L, 2L));

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(responsavelRepository.findAllById(Arrays.asList(1L, 2L)))
                .thenReturn(Arrays.asList(responsavel, responsavel2));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        verify(projetoRepository, times(1)).findById(1L);
        verify(responsavelRepository, times(1)).findAllById(Arrays.asList(1L, 2L));
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
    }

    @Test
    void atualizarProjetoParaStatusIniciar() {
        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setStatus(Status.INICIAR);

        Projeto projetoAtualizado = ProjetoTestBuilder.builder().build().build();
        projetoAtualizado.setId(1L);
        projetoAtualizado.setStatus(Status.INICIAR);

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);
        when(projetoStatusService.alterarStatus(eq(1L), any(StatusProjetoInput.class))).thenReturn(projetoAtualizado);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals(Status.INICIAR, resultado.getStatus());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
        verify(projetoStatusService, times(1)).alterarStatus(eq(1L), any(StatusProjetoInput.class));
    }

    @Test
    void atualizarProjetoParaStatusAndamento() {
        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setStatus(Status.ANDAMENTO);

        Projeto projetoAtualizado = ProjetoTestBuilder.builder().build().build();
        projetoAtualizado.setId(1L);
        projetoAtualizado.setStatus(Status.ANDAMENTO);

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);
        when(projetoStatusService.alterarStatus(eq(1L), any(StatusProjetoInput.class))).thenReturn(projetoAtualizado);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals(Status.ANDAMENTO, resultado.getStatus());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
        verify(projetoStatusService, times(1)).alterarStatus(eq(1L), any(StatusProjetoInput.class));
    }

    @Test
    void atualizarProjetoParaStatusConcluido() {
        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setStatus(Status.CONCLUIDO);

        Projeto projetoAtualizado = ProjetoTestBuilder.builder().build().build();
        projetoAtualizado.setId(1L);
        projetoAtualizado.setStatus(Status.CONCLUIDO);
        projetoAtualizado.setDataTerminoRealizado(LocalDateTime.now());

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);
        when(projetoStatusService.alterarStatus(eq(1L), any(StatusProjetoInput.class))).thenReturn(projetoAtualizado);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals(Status.CONCLUIDO, resultado.getStatus());
        assertNotNull(resultado.getDataTerminoRealizado());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
        verify(projetoStatusService, times(1)).alterarStatus(eq(1L), any(StatusProjetoInput.class));
    }

    @Test
    void atualizarProjetoParaStatusAtrasado() {
        ProjetoInput inputAtualizado = new ProjetoInput();
        inputAtualizado.setStatus(Status.ATRASADO);

        Projeto projetoAtualizado = ProjetoTestBuilder.builder().build().build();
        projetoAtualizado.setId(1L);
        projetoAtualizado.setStatus(Status.ATRASADO);

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(projetoRepository.saveAndFlush(any(Projeto.class))).thenReturn(projeto);
        when(projetoStatusService.alterarStatus(eq(1L), any(StatusProjetoInput.class))).thenReturn(projetoAtualizado);

        Projeto resultado = projetoService.atualizarProjeto(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals(Status.ATRASADO, resultado.getStatus());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).saveAndFlush(any(Projeto.class));
        verify(projetoStatusService, times(1)).alterarStatus(eq(1L), any(StatusProjetoInput.class));
    }

    @Test
    void atualizarProjetoNaoEncontrado() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> projetoService.atualizarProjeto(1L, projetoInput)
        );

        assertEquals("Projeto com ID 1 não encontrado.", exception.getMessage());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, never()).save(any());
    }

    @Test
    void deletarProjeto() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        doNothing().when(projetoRepository).delete(projeto);

        assertDoesNotThrow(() -> projetoService.deletarProjeto(1L));

        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, times(1)).delete(projeto);
    }

    @Test
    void deletarProjetoNaoEncontrado() {
        when(projetoRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> projetoService.deletarProjeto(1L)
        );

        assertEquals("Projeto com ID 1 não encontrado.", exception.getMessage());
        verify(projetoRepository, times(1)).findById(1L);
        verify(projetoRepository, never()).delete((Projeto) any());
    }
}
