package com.gabrielf.dolar_bot.scheduler;

import com.gabrielf.dolar_bot.exception.CotacaoIndisponivelException;
import com.gabrielf.dolar_bot.exception.NotificacaoFalhouException;
import com.gabrielf.dolar_bot.service.AlertaDolarService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class VerificacaoAgendadaTest {

    @Mock
    private AlertaDolarService service;

    @InjectMocks
    private VerificacaoAgendada job;


    @Test
    void naoDevePropagarFalhaDaApiDeCotacao() {
        doThrow(new CotacaoIndisponivelException("API fora do ar"))
                .when(service).verificarCotacao();

        assertThatCode(() -> job.executar()).doesNotThrowAnyException();
    }

    @Test
    void naoDevePropagarFalhaDoTelegram() {
        doThrow(new NotificacaoFalhouException("Telegram fora do ar"))
                .when(service).verificarCotacao();

        assertThatCode(() -> job.executar()).doesNotThrowAnyException();
    }

    @Test
    void naoDevePropagarErroInesperado() {
        doThrow(new IllegalStateException("bug"))
                .when(service).verificarCotacao();

        assertThatCode(() -> job.executar()).doesNotThrowAnyException();

    }
}
