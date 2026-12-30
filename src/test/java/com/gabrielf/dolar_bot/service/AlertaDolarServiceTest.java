package com.gabrielf.dolar_bot.service;

import com.gabrielf.dolar_bot.client.CotacaoClient;
import com.gabrielf.dolar_bot.client.TelegramClient;
import com.gabrielf.dolar_bot.dto.Cotacao;
import com.gabrielf.dolar_bot.exception.NotificacaoFalhouException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlertaDolarServiceTest {

    @Mock
    private CotacaoClient cotacaoClient;

    @Mock
    private TelegramClient telegramClient;

    private AlertaDolarService service;

    @BeforeEach
    void setUp() {
        service = new AlertaDolarService(cotacaoClient, telegramClient, new BigDecimal("5.00"));

    }

    private Cotacao cotacaoCom(String bid) {
        return new Cotacao(new BigDecimal(bid), new BigDecimal(bid), "2026-12-30 10:00:00");

    }

    @Test
    void naoDeveAvisarQuandoDolarEstaAcimaDoAlvo() {
        when(cotacaoClient.buscarDolar()).thenReturn(cotacaoCom("5.20"));

        service.verificarCotacao();

        verify(telegramClient, never()).enviarMensagem(anyString());
    }

    @Test
    void deveAvisarQuandoDolarCaiAbaixoDoAlvo() {
        when(cotacaoClient.buscarDolar()).thenReturn(cotacaoCom("4.95"));

        service.verificarCotacao();

        verify(telegramClient, times(1)).enviarMensagem(anyString());
    }

    @Test
    void deveAvisarQuandoDolarEstaExatamenteNoAlvo() {
        when(cotacaoClient.buscarDolar()).thenReturn(cotacaoCom("5.0000"));

        service.verificarCotacao();

        verify(telegramClient, times(1)).enviarMensagem(anyString());
    }

    @Test
    void naoDeveRepetirAvisoEnquantoContinuaAbaixoDoAlvo() {
        when(cotacaoClient.buscarDolar())
                .thenReturn(cotacaoCom("4.95"), cotacaoCom("4.90"), cotacaoCom("4.97"));

        service.verificarCotacao();
        service.verificarCotacao();
        service.verificarCotacao();

        verify(telegramClient, times(1)).enviarMensagem(anyString());
    }

    @Test
    void deveAvisarDeNovoDepoisQueODolarSubiuEVoltouACair() {
        when(cotacaoClient.buscarDolar())
                .thenReturn(cotacaoCom("4.95"), cotacaoCom("5.30"), cotacaoCom("4.90"));

        service.verificarCotacao();
        service.verificarCotacao();
        service.verificarCotacao();

        verify(telegramClient, times(2)).enviarMensagem(anyString());
    }

    @Test
    void deveTentarAvisarDeNovoSeOEnvioFalhou() {
        when(cotacaoClient.buscarDolar()).thenReturn(cotacaoCom("4.95"));
        doThrow(new NotificacaoFalhouException("Telegram fora do ar"))
                .doNothing()
                .when(telegramClient).enviarMensagem(anyString());

        assertThatThrownBy(() -> service.verificarCotacao())
                .isInstanceOf(NotificacaoFalhouException.class);

        service.verificarCotacao();

        verify(telegramClient, times(2)).enviarMensagem(anyString());

    }

}
