package com.example.demo.utils;

import com.example.demo.domain.constants.Status;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.entities.Responsavel;
import lombok.Builder;
import lombok.Singular;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Builder
public class ProjetoTestBuilder {

    private static final LocalDateTime AGORA = LocalDateTime.now();
    
    @Builder.Default
    private Long id = 1L;
    
    @Builder.Default
    private String nome = "Projeto Teste";
    
    @Builder.Default
    private Status status = Status.INICIAR;
    
    @Builder.Default
    private Integer diasAtraso = 0;
    
    @Builder.Default
    private BigDecimal percentualTempoRestante = BigDecimal.valueOf(100.0);
    
    @Builder.Default
    private LocalDateTime dataInicioPrevisto = AGORA.plusDays(5);
    
    @Builder.Default
    private LocalDateTime dataPrevisaoTermino = AGORA.plusDays(15);
    
    private LocalDateTime dataInicioRealizado;

    private LocalDateTime dataTerminoRealizado;

    @Singular("responsavel")
    private Set<Responsavel> responsaveis;
    
    @Builder.Default
    private LocalDateTime dataCriacao = AGORA;
    
    private LocalDateTime dataAtualizacao;
    
    @Builder.Default
    private String usuarioCriacao = "admin";
    
    private String usuarioAtualizacao;

    public Projeto build() {
        Projeto projeto = new Projeto();
        projeto.setId(id);
        projeto.setNome(nome);
        projeto.setStatus(status);
        projeto.setDiasAtraso(diasAtraso);
        projeto.setPercentualTempoRestante(percentualTempoRestante);
        projeto.setDataInicioPrevisto(dataInicioPrevisto);
        projeto.setDataPrevisaoTermino(dataPrevisaoTermino);
        projeto.setDataInicioRealizado(dataInicioRealizado);
        projeto.setDataTerminoRealizado(dataTerminoRealizado);
        projeto.setResponsaveis(responsaveis);
        projeto.setDataCriacao(dataCriacao);
        projeto.setDataAtualizacao(dataAtualizacao);
        projeto.setUsuarioCriacao(usuarioCriacao);
        projeto.setUsuarioAtualizacao(usuarioAtualizacao);
        return projeto;
    }


    public static Projeto umProjetoEmAndamento() {
        return ProjetoTestBuilder.builder()
                .status(Status.ANDAMENTO)
                .dataInicioPrevisto(AGORA.minusDays(5))
                .dataPrevisaoTermino(AGORA.plusDays(10))
                .dataInicioRealizado(AGORA.minusDays(3))
                .percentualTempoRestante(BigDecimal.valueOf(66.67))
                .build()
                .build();
    }

    public static Projeto umProjetoAtrasado() {
        return ProjetoTestBuilder.builder()
                .status(Status.ATRASADO)
                .dataInicioPrevisto(AGORA.minusDays(20))
                .dataPrevisaoTermino(AGORA.minusDays(5))
                .dataInicioRealizado(AGORA.minusDays(18))
                .diasAtraso(5)
                .percentualTempoRestante(BigDecimal.ZERO)
                .build()
                .build();
    }

    public static Projeto umProjetoConcluido() {
        return ProjetoTestBuilder.builder()
                .status(Status.CONCLUIDO)
                .dataInicioPrevisto(AGORA.minusDays(15))
                .dataPrevisaoTermino(AGORA.minusDays(2))
                .dataInicioRealizado(AGORA.minusDays(14))
                .dataTerminoRealizado(AGORA.minusDays(3))
                .percentualTempoRestante(BigDecimal.ZERO)
                .build().build();
    }

    public static Projeto umProjetoNaoIniciado() {
        return ProjetoTestBuilder.builder()
                .status(Status.INICIAR)
                .dataInicioPrevisto(AGORA.plusDays(10))
                .dataPrevisaoTermino(AGORA.plusDays(30))
                .percentualTempoRestante(BigDecimal.valueOf(100.0))
                .build().build();
    }

    public static Projeto umProjetoComDatas(LocalDateTime inicio, LocalDateTime termino) {
        return ProjetoTestBuilder.builder()
                .dataInicioPrevisto(inicio)
                .dataPrevisaoTermino(termino)
                .build().build();
    }
}