package com.example.demo.services.impl;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.exceptions.InvalidStatusTransitionException;
import com.example.demo.utils.ProjetoTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.example.demo.utils.ProjetoTestBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do Serviço de Cálculo de Tempo Restante")
class CalculoTempoRestanteServiceImplTest {

    @InjectMocks
    private CalculoTempoRestanteServiceImpl service;

    private LocalDateTime hoje;

    @BeforeEach
    void setup() {
        hoje = LocalDateTime.now();
    }

    @Test
    @DisplayName("Deve retornar 100.00 quando projeto não foi iniciado")
    void deveRetornarCemQuandoProjetoNaoIniciado() {
        Projeto projeto = umProjetoNaoIniciado();

        BigDecimal resultado = service.calcular(projeto);

        assertEquals(new BigDecimal("100.00"), resultado);
    }

    @Test
    @DisplayName("Deve retornar 0.00 quando data de início é nula")
    void deveRetornarZeroQuandoDataInicioNula() {
        Projeto projeto = ProjetoTestBuilder.builder()
                .dataInicioPrevisto(null)
                .dataPrevisaoTermino(hoje.plusDays(10))
                .status(Status.INICIAR)
                .build().build();

        BigDecimal resultado = service.calcular(projeto);

        assertEquals(new BigDecimal("0.00"), resultado);
    }

    @Test
    @DisplayName("Deve retornar 66.67% para um projeto com 15 dias que passou apenas 5 dias")
    void deveRetornarCalcularProjetoTempoRestanteCorretamente() {
        Projeto projeto = umProjetoEmAndamento();

        BigDecimal resultado = service.calcular(projeto);

        assertEquals(0, resultado.compareTo(BigDecimal.valueOf(66.67)));
    }

    @Test
    @DisplayName("Deve calcular 50% de tempo restante do projeto")
    void deveCalcularCinquentaPorCentoCorretamente() {
        Projeto projeto = ProjetoTestBuilder.builder()
                .dataInicioPrevisto(hoje.minusDays(10))
                .dataPrevisaoTermino(hoje.plusDays(10))
                .status(Status.ANDAMENTO)
                .build().build();


        BigDecimal resultado = service.calcular(projeto);

        assertEquals(new BigDecimal("50.00"), resultado);
    }

    @Test
    @DisplayName("Deve retornar 0.00 quando projeto atrasado")
    void deveRetornarZeroQuandoProjetoAtrasado() {
        Projeto projeto = umProjetoAtrasado();

        BigDecimal resultado = service.calcular(projeto);

        assertEquals(new BigDecimal("0.00"), resultado);
    }

    @Test
    @DisplayName("Deve retornar 0.00 quando projeto concluído")
    void deveRetornarZeroQuandoProjetoConcluido() {
        Projeto projeto = umProjetoConcluido();

        BigDecimal resultado = service.calcular(projeto);

        assertEquals(new BigDecimal("0.00"), resultado);
    }

    @Test
    @DisplayName("Deve lançar exceção quando status inconsistente")
    void deveLancarExcecaoQuandoStatusInconsistente() {

        Projeto projeto = ProjetoTestBuilder.builder()
                .dataInicioPrevisto(hoje.minusDays(5))
                .dataPrevisaoTermino(hoje.plusDays(5))
                .status(Status.INICIAR)
                .build().build();

        assertThrows(
                InvalidStatusTransitionException.class,
                () -> service.calcular(projeto)
        );
    }

}