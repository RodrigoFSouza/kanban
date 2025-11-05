package com.example.demo.services;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.exceptions.InvalidStatusTransitionException;
import com.example.demo.domain.graphql.inputs.StatusProjetoInput;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.services.impl.ProjetoStatusServiceImpl;
import com.example.demo.utils.ProjetoTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do Serviço de Alteração de Status")
class ProjetoStatusServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @InjectMocks
    private ProjetoStatusServiceImpl service;

    private static final Long PROJETO_ID = 1L;
    private StatusProjetoInput input;
    private LocalDateTime hoje;

    private Projeto projeto;

    @BeforeEach
    void setUp() {
        hoje = LocalDateTime.now();
        input = StatusProjetoInput.builder().build();
    }

    @Test
    void alterarStatus() {
    }

    @Nested
    @DisplayName("Testes de Status Já Definido")
    class StatusJaDefinidoTests {

        @Test
        @DisplayName("Deve retornar projeto sem alterações quando status já está definido")
        void deveRetornarProjetoSemAlteracoesQuandoStatusJaDefinido() {
            Projeto projeto = ProjetoTestBuilder.builder()
                    .id(PROJETO_ID)
                    .status(Status.ANDAMENTO)
                    .build().build();

            input.setNovoStatus(Status.ANDAMENTO);
            when(projetoRepository.findById(PROJETO_ID)).thenReturn(Optional.of(projeto));

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.ANDAMENTO, resultado.getStatus());
            verify(projetoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Transições de Status INICIAR")
    class TransicoesDeIniciarTests {


        @BeforeEach
        void setUp() {
            projeto = ProjetoTestBuilder.umProjetoNaoIniciado();
            when(projetoRepository.findById(PROJETO_ID)).thenReturn(Optional.of(projeto));
        }

        @Test
        @DisplayName("Deve transicionar de INICIAR para ANDAMENTO e definir data de início")
        void deveTransicionarDeIniciarParaAndamento() {
            input.setNovoStatus(Status.ANDAMENTO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.ANDAMENTO, resultado.getStatus());
            assertNotNull(resultado.getDataInicioRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve transicionar de INICIAR para ATRASADO quando após data prevista")
        void deveTransicionarDeIniciarParaAtrasado() {
            projeto.setDataInicioPrevisto(hoje.minusDays(5));
            input.setNovoStatus(Status.ATRASADO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.ATRASADO, resultado.getStatus());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve lançar exceção ao marcar ATRASADO antes do início previsto")
        void deveLancarExcecaoAoMarcarAtrasadoAntesDoInicioPrevisto() {
            projeto.setDataInicioPrevisto(hoje.plusDays(5));
            input.setNovoStatus(Status.ATRASADO);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("antes do início previsto"));
            verify(projetoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve transicionar de INICIAR para CONCLUIDO e definir data de término")
        void deveTransicionarDeIniciarParaConcluido() {
            input.setNovoStatus(Status.CONCLUIDO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.CONCLUIDO, resultado.getStatus());
            assertNotNull(resultado.getDataTerminoRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }
    }

    @Nested
    @DisplayName("Transições de Status ANDAMENTO")
    class TransicoesDeAndamentoTests {

        @BeforeEach
        void setUp() {
            projeto = ProjetoTestBuilder.umProjetoEmAndamento();
            when(projetoRepository.findById(PROJETO_ID)).thenReturn(Optional.of(projeto));
        }

        @Test
        @DisplayName("Deve transicionar de ANDAMENTO para INICIAR e remover data de início")
        void deveTransicionarDeAndamentoParaIniciar() {
            input.setNovoStatus(Status.INICIAR);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.INICIAR, resultado.getStatus());
            assertNull(resultado.getDataInicioRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve transicionar de ANDAMENTO para CONCLUIDO e definir data de término")
        void deveTransicionarDeAndamentoParaConcluido() {
            input.setNovoStatus(Status.CONCLUIDO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.CONCLUIDO, resultado.getStatus());
            assertNotNull(resultado.getDataTerminoRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar transicionar de ANDAMENTO para ATRASADO")
        void deveLancarExcecaoAoTransicionarDeAndamentoParaAtrasado() {
            input.setNovoStatus(Status.ATRASADO);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("Transição inválida"));
            verify(projetoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Transições de Status ATRASADO")
    class TransicoesDeAtrasadoTests {

        @BeforeEach
        void setUp() {
            projeto = ProjetoTestBuilder.umProjetoAtrasado();
            when(projetoRepository.findById(PROJETO_ID)).thenReturn(Optional.of(projeto));
        }

        @Test
        @DisplayName("Deve transicionar de ATRASADO para CONCLUIDO")
        void deveTransicionarDeAtrasadoParaConcluido() {
            input.setNovoStatus(Status.CONCLUIDO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.CONCLUIDO, resultado.getStatus());
            assertNotNull(resultado.getDataTerminoRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar transicionar de ATRASADO para INICIAR")
        void deveLancarExcecaoAoTransicionarDeAtrasadoParaIniciar() {
            input.setNovoStatus(Status.INICIAR);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("Transição inválida"));
            verify(projetoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar transicionar de ATRASADO para ANDAMENTO")
        void deveLancarExcecaoAoTransicionarDeAtrasadoParaAndamento() {
            input.setNovoStatus(Status.ANDAMENTO);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("Transição inválida"));
            verify(projetoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Transições de Status CONCLUIDO")
    class TransicoesDeConcluidoTests {

        @BeforeEach
        void setUp() {
            projeto = ProjetoTestBuilder.umProjetoConcluido();
            when(projetoRepository.findById(PROJETO_ID)).thenReturn(Optional.of(projeto));
        }

        @Test
        @DisplayName("Deve reabrir projeto de CONCLUIDO para ANDAMENTO quando dentro do prazo")
        void deveReabrirProjetoDeConcluidoParaAndamento() {
            projeto.setDataPrevisaoTermino(hoje.plusDays(5));
            input.setNovoStatus(Status.ANDAMENTO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.ANDAMENTO, resultado.getStatus());
            assertNull(resultado.getDataTerminoRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve lançar exceção ao reabrir para ANDAMENTO quando prazo vencido")
        void deveLancarExcecaoAoReabrirParaAndamentoQuandoPrazoVencido() {
            projeto.setDataPrevisaoTermino(hoje.minusDays(5));
            input.setNovoStatus(Status.ANDAMENTO);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("ficaria atrasado"));
            verify(projetoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve reabrir projeto de CONCLUIDO para ATRASADO quando prazo vencido")
        void deveReabrirProjetoDeConcluidoParaAtrasado() {
            projeto.setDataPrevisaoTermino(hoje.minusDays(5));
            input.setNovoStatus(Status.ATRASADO);

            Projeto resultado = service.alterarStatus(PROJETO_ID, input);

            assertEquals(Status.ATRASADO, resultado.getStatus());
            assertNull(resultado.getDataTerminoRealizado());
            verify(projetoRepository, times(1)).save(projeto);
        }

        @Test
        @DisplayName("Deve lançar exceção ao marcar ATRASADO quando ainda não há atraso")
        void deveLancarExcecaoAoMarcarAtrasadoQuandoNaoHaAtraso() {
            projeto.setDataPrevisaoTermino(hoje.plusDays(5));
            input.setNovoStatus(Status.ATRASADO);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("ainda não foi ultrapassada"));
            verify(projetoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar transicionar de CONCLUIDO para INICIAR")
        void deveLancarExcecaoAoTransicionarDeConcluidoParaIniciar() {
            input.setNovoStatus(Status.INICIAR);

            InvalidStatusTransitionException exception = assertThrows(
                    InvalidStatusTransitionException.class,
                    () -> service.alterarStatus(PROJETO_ID, input)
            );

            assertTrue(exception.getMessage().contains("Transição inválida"));
            verify(projetoRepository, never()).save(any());
        }
    }
}