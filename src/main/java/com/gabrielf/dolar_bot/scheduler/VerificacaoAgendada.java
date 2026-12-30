package com.gabrielf.dolar_bot.scheduler;

import com.gabrielf.dolar_bot.exception.CotacaoIndisponivelException;
import com.gabrielf.dolar_bot.exception.NotificacaoFalhouException;
import com.gabrielf.dolar_bot.service.AlertaDolarService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class VerificacaoAgendada {

    private static final Logger log = LoggerFactory.getLogger(VerificacaoAgendada.class);

    private final AlertaDolarService service;


    public VerificacaoAgendada(AlertaDolarService service) {
        this.service = service;

    }

    @Scheduled(cron = "${bot.schedule-cron}", zone = "America/Sao_Paulo")
    public void executar() {
        try {
            service.verificarCotacao();

        } catch (CotacaoIndisponivelException | NotificacaoFalhouException e) {
            log.warn("Verificação falhou, nova tentativa na próxima rodada: {}", e.getMessage());

        } catch (RuntimeException e) {
            log.error("Erro inesperado na verificação", e);
        }
    }
}
