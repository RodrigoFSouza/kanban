package com.example.demo.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class CalcularDiasAtrasoProjeto {
    private CalcularDiasAtrasoProjeto() {
        throw new IllegalStateException("Utility class");
    }

    public static long calcularDiasAtrasoProjeto(LocalDateTime dataPrevisaoTermino, LocalDateTime dataConclusao) {
        if (dataConclusao.isAfter(dataPrevisaoTermino)) {
            return ChronoUnit.DAYS.between(dataPrevisaoTermino, dataConclusao);
        }
        return 0;
    }
}
