package com.example.demo.services.impl;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.exceptions.InvalidStatusTransitionException;
import com.example.demo.services.CalculoTempoRestanteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static java.util.Objects.nonNull;

@Service
public class CalculoTempoRestanteServiceImpl implements CalculoTempoRestanteService {
    private static final BigDecimal PERCENTUAL_MAXIMO = new BigDecimal("100.00");
    private static final BigDecimal TEMPO_RESTANTE_ZERADO = new BigDecimal("0.00");
    private static final int ESCALA_PERCENTUAL = 2;
    private static final RoundingMode MODO_ARREDONDAMENTO = RoundingMode.UP;

    @Override
    public BigDecimal calcular(Projeto projeto) {
        validarStatusCoerente(projeto);

        if (!possuiDatasValidas(projeto)) {
            return TEMPO_RESTANTE_ZERADO;
        }

        if (isProjetoConcluido(projeto)) {
            return TEMPO_RESTANTE_ZERADO;
        }

        LocalDateTime hoje = LocalDateTime.now();

        if (isProjetoAtrasado(projeto, hoje)) {
            return TEMPO_RESTANTE_ZERADO;
        }

        if (isProjetoNaoIniciado(projeto, hoje)) {
            return PERCENTUAL_MAXIMO;
        }

        return calcularPercentualRestante(projeto, hoje);
    }

    private BigDecimal calcularPercentualRestante(Projeto projeto, LocalDateTime hoje) {
        LocalDateTime inicioPrevisto = projeto.getDataInicioPrevisto();
        LocalDateTime terminoPrevisto = projeto.getDataPrevisaoTermino();

        long totalDias = ChronoUnit.DAYS.between(inicioPrevisto, terminoPrevisto);

        if (totalDias <= 0) {
            return TEMPO_RESTANTE_ZERADO.setScale(ESCALA_PERCENTUAL, MODO_ARREDONDAMENTO);
        }

        long diasUsados = ChronoUnit.DAYS.between(inicioPrevisto, hoje);
        long diasRestantes = totalDias - diasUsados;

        BigDecimal totalDiasBD = BigDecimal.valueOf(totalDias);
        BigDecimal diasRestantesBD = BigDecimal.valueOf(diasRestantes);
        BigDecimal cem = BigDecimal.valueOf(100);

        BigDecimal percentual = diasRestantesBD
                .divide(totalDiasBD, 4, MODO_ARREDONDAMENTO)
                .multiply(cem)
                .setScale(ESCALA_PERCENTUAL, MODO_ARREDONDAMENTO);

        return limitarPercentual(percentual);
    }

    private BigDecimal limitarPercentual(BigDecimal percentual) {
        BigDecimal percentualMinimo = BigDecimal.ZERO.setScale(ESCALA_PERCENTUAL, MODO_ARREDONDAMENTO);
        BigDecimal percentualMaximo = BigDecimal.valueOf(100).setScale(ESCALA_PERCENTUAL, MODO_ARREDONDAMENTO);

        if (percentual.compareTo(percentualMinimo) < 0) {
            return percentualMinimo;
        }

        if (percentual.compareTo(percentualMaximo) > 0) {
            return percentualMaximo;
        }

        return percentual.setScale(ESCALA_PERCENTUAL, MODO_ARREDONDAMENTO);
    }

    private void validarStatusCoerente(Projeto projeto) {
        Status statusEsperado = determinarStatusEsperado(projeto);

        if (statusEsperado != projeto.getStatus()) {
            lancarExcecaoInconsistencia(projeto.getStatus(), statusEsperado);
        }
    }

    private Status determinarStatusEsperado(Projeto projeto) {
        if (!possuiDatasValidas(projeto)) {
            return Status.INICIAR;
        }

        LocalDateTime hoje = LocalDateTime.now();
        LocalDateTime inicioPrevisto = projeto.getDataInicioPrevisto();
        LocalDateTime terminoPrevisto = projeto.getDataPrevisaoTermino();

        if (projeto.getStatus() == Status.CONCLUIDO) {
            return Status.CONCLUIDO;
        }

        if (hoje.isBefore(inicioPrevisto)) {
            return Status.INICIAR;
        }

        if (hoje.isAfter(terminoPrevisto)) {
            return Status.ATRASADO;
        }

        return Status.ANDAMENTO;
    }

    private void lancarExcecaoInconsistencia(Status statusAtual, Status statusEsperado) {
        throw new InvalidStatusTransitionException(
                String.format(
                        "Inconsistência detectada, o status deveria ser %s porém o status detectado foi %s.",
                        statusAtual,
                        statusEsperado
                )
        );
    }

    private boolean possuiDatasValidas(Projeto projeto) {
        return nonNull(projeto.getDataInicioPrevisto()) && nonNull(projeto.getDataPrevisaoTermino());
    }

    private boolean isProjetoConcluido(Projeto projeto) {
        return projeto.getStatus() == Status.CONCLUIDO;
    }

    private boolean isProjetoAtrasado(Projeto projeto, LocalDateTime hoje) {
        return hoje.isAfter(projeto.getDataPrevisaoTermino()) && !isProjetoConcluido(projeto);
    }

    private boolean isProjetoNaoIniciado(Projeto projeto, LocalDateTime hoje) {
        return hoje.isBefore(projeto.getDataInicioPrevisto());
    }
}