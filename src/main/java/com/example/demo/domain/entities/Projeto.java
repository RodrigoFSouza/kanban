package com.example.demo.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.domain.constants.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "projetos")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Projeto extends BaseEntity {

    @NotBlank(message = "O nome é obrigatório")
    @Column(name = "nome", nullable = false)
    @EqualsAndHashCode.Include
    private String nome;

    @NotNull(message = "O status é obrigatório")
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "dias_atraso")
    private Integer diasAtraso;

    @Column(name = "percentual_tempo_restante")
    private BigDecimal percentualTempoRestante;

    @Column(name = "data_inicio_previsto")
    private LocalDateTime dataInicioPrevisto;
    
    @Column(name = "data_previsao_termino")
    private LocalDateTime dataPrevisaoTermino;
    
    @Column(name = "data_inicio_realizado")
    private LocalDateTime dataInicioRealizado;
    
    @Column(name = "data_termino_realizado")
    private LocalDateTime dataTerminoRealizado;

    @Size(min = 1, message = "O projeto deve ter pelo menos um responsável")
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "projeto_responsavel",
        joinColumns = @JoinColumn(name = "projeto_id"),
        inverseJoinColumns = @JoinColumn(name = "responsavel_id")
    )
    private Set<Responsavel> responsaveis;
}
