package com.example.demo.services;

import com.example.demo.domain.entities.Projeto;

import java.math.BigDecimal;

public interface CalculoTempoRestanteService {
    BigDecimal calcular(Projeto projeto);
}
