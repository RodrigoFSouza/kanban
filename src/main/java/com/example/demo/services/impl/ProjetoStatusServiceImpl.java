package com.example.demo.services.impl;

import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.graphql.inputs.StatusProjetoInput;
import com.example.demo.domain.exceptions.InvalidStatusTransitionException;
import com.example.demo.domain.constants.Status;
import com.example.demo.repositories.ProjetoRepository;
import com.example.demo.services.ProjetoStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjetoStatusServiceImpl implements ProjetoStatusService {

    private final ProjetoRepository projetoRepository;

    private static final Map<Status, Set<Status>> TRANSICOES_VALIDAS = Map.of(
            Status.INICIAR, Set.of(Status.ANDAMENTO, Status.ATRASADO, Status.CONCLUIDO),
            Status.ANDAMENTO, Set.of(Status.INICIAR, Status.CONCLUIDO),
            Status.ATRASADO, Set.of(Status.CONCLUIDO),
            Status.CONCLUIDO, Set.of(Status.ANDAMENTO, Status.ATRASADO)
    );

    @Override
    public Projeto alterarStatus(Long projetoId, StatusProjetoInput input) {
        Projeto projeto = buscarProjeto(projetoId);
        Status statusAtual = projeto.getStatus();
        Status novoStatus = input.getNovoStatus();

        logTentativaAlteracao(projeto, statusAtual, novoStatus);

        if (isStatusJaDefinido(statusAtual, novoStatus)) {
            logStatusJaDefinido(novoStatus);
            return projeto;
        }

        validarTransicao(statusAtual, novoStatus);
        executarTransicao(projeto, statusAtual, novoStatus);

        atualizarStatusProjeto(projeto, novoStatus);

        logSucessoAlteracao(projeto, novoStatus);
        return projeto;
    }

    private Projeto buscarProjeto(Long projetoId) {
        return projetoRepository.findById(projetoId)
                .orElseThrow(() -> new InvalidStatusTransitionException("Projeto não encontrado."));
    }

    private boolean isStatusJaDefinido(Status atual, Status novo) {
        return atual == novo;
    }

    private void validarTransicao(Status statusAtual, Status novoStatus) {
        Set<Status> transicoesPermitidas = TRANSICOES_VALIDAS.get(statusAtual);

        if (transicoesPermitidas == null || !transicoesPermitidas.contains(novoStatus)) {
            throw new InvalidStatusTransitionException(
                    String.format("Transição inválida: %s → %s", statusAtual, novoStatus)
            );
        }
    }

    private void executarTransicao(Projeto projeto, Status statusAtual, Status novoStatus) {
        switch (statusAtual) {
            case INICIAR -> executarTransicaoDeIniciar(projeto, novoStatus);
            case ANDAMENTO -> executarTransicaoDeAndamento(projeto, novoStatus);
            case ATRASADO -> executarTransicaoDeAtrasado(projeto, novoStatus);
            case CONCLUIDO -> executarTransicaoDeConcluido(projeto, novoStatus);
            default -> throw new InvalidStatusTransitionException("Status atual desconhecido: " + statusAtual);
        }
    }

    private void executarTransicaoDeIniciar(Projeto projeto, Status novoStatus) {
        LocalDateTime agora = LocalDateTime.now();

        switch (novoStatus) {
            case ANDAMENTO -> iniciarProjeto(projeto, agora);
            case ATRASADO -> validarAtrasoPossivel(projeto, agora);
            case CONCLUIDO -> concluirProjetoSemIniciar(projeto, agora);
            default -> throw new InvalidStatusTransitionException("Transição inválida de INICIAR para: " + novoStatus);
        }
    }

    private void executarTransicaoDeAndamento(Projeto projeto, Status novoStatus) {
        switch (novoStatus) {
            case INICIAR -> reverterInicioProjeto(projeto);
            case CONCLUIDO -> concluirProjeto(projeto, LocalDateTime.now());
            default -> throw new InvalidStatusTransitionException("Transição inválida de ANDAMENTO para: " + novoStatus);
        }
    }

    private void executarTransicaoDeAtrasado(Projeto projeto, Status novoStatus) {
        if (novoStatus == Status.CONCLUIDO) {
            concluirProjeto(projeto, LocalDateTime.now());
        }
    }

    private void executarTransicaoDeConcluido(Projeto projeto, Status novoStatus) {
        LocalDateTime agora = LocalDateTime.now();

        switch (novoStatus) {
            case ANDAMENTO -> reabrirProjetoParaAndamento(projeto, agora);
            case ATRASADO -> reabrirProjetoComoAtrasado(projeto, agora);
            default -> throw new InvalidStatusTransitionException("Transição inválida de CONCLUIDO para: " + novoStatus);
        }
    }

    private void iniciarProjeto(Projeto projeto, LocalDateTime dataInicio) {
        projeto.setDataInicioRealizado(dataInicio);
        log.debug("Projeto iniciado em: {}", dataInicio);
    }

    private void concluirProjeto(Projeto projeto, LocalDateTime dataTermino) {
        projeto.setDataTerminoRealizado(dataTermino);
        log.debug("Projeto concluído em: {}", dataTermino);
    }

    private void concluirProjetoSemIniciar(Projeto projeto, LocalDateTime dataTermino) {
        projeto.setDataTerminoRealizado(dataTermino);
        log.debug("Projeto concluído sem registro de início em: {}", dataTermino);
    }

    private void reverterInicioProjeto(Projeto projeto) {
        projeto.setDataInicioRealizado(null);
        log.debug("Início do projeto revertido");
    }

    private void reabrirProjetoParaAndamento(Projeto projeto, LocalDateTime agora) {
        validarReaberturaParaAndamento(projeto, agora);
        projeto.setDataTerminoRealizado(null);
        log.debug("Projeto reaberto para status EM ANDAMENTO");
    }

    private void reabrirProjetoComoAtrasado(Projeto projeto, LocalDateTime agora) {
        validarReaberturaComoAtrasado(projeto, agora);
        projeto.setDataTerminoRealizado(null);
        log.debug("Projeto reaberto como ATRASADO");
    }


    private void validarAtrasoPossivel(Projeto projeto, LocalDateTime agora) {
        if (agora.isBefore(projeto.getDataInicioPrevisto())) {
            throw new InvalidStatusTransitionException(
                    "Não é possível marcar como ATRASADO antes do início previsto."
            );
        }
    }

    private void validarReaberturaParaAndamento(Projeto projeto, LocalDateTime agora) {
        if (agora.isAfter(projeto.getDataPrevisaoTermino())) {
            throw new InvalidStatusTransitionException(
                    "Não é possível reabrir para ANDAMENTO: o projeto ficaria atrasado. " +
                            "Ajuste a data de previsão de término para uma data futura."
            );
        }
    }

    private void validarReaberturaComoAtrasado(Projeto projeto, LocalDateTime agora) {
        if (!agora.isAfter(projeto.getDataPrevisaoTermino())) {
            throw new InvalidStatusTransitionException(
                    "Não é possível marcar como ATRASADO: a data de previsão de término ainda não foi ultrapassada."
            );
        }
    }

    private void atualizarStatusProjeto(Projeto projeto, Status novoStatus) {
        projeto.setStatus(novoStatus);
        projetoRepository.save(projeto);
    }

    private void logTentativaAlteracao(Projeto projeto, Status atual, Status novo) {
        log.info("Iniciando alteração de status do projeto '{}' [ID: {}]: {} → {}",
                projeto.getNome(), projeto.getId(), atual, novo);
    }

    private void logStatusJaDefinido(Status status) {
        log.warn("Status já está definido como: {}", status);
    }

    private void logSucessoAlteracao(Projeto projeto, Status novoStatus) {
        log.info("Status do projeto '{}' [ID: {}] atualizado com sucesso para: {}",
                projeto.getNome(), projeto.getId(), novoStatus);
    }
}