package com.gabrielf.dolar_bot.service;

import com.gabrielf.dolar_bot.client.CotacaoClient;
import com.gabrielf.dolar_bot.client.TelegramClient;
import com.gabrielf.dolar_bot.dto.Cotacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class AlertaDolarService {

    private static final Logger log = LoggerFactory.getLogger(AlertaDolarService.class);
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final CotacaoClient cotacaoClient;
    private final TelegramClient telegramClient;
    private final BigDecimal valorAlvo;

    private boolean abaixoDoAlvo = false;


    public AlertaDolarService(CotacaoClient cotacaoClient,
                              TelegramClient telegramClient,
                              @Value("${bot.target-price}") BigDecimal valorAlvo) {
        this.cotacaoClient = cotacaoClient;
        this.telegramClient = telegramClient;
        this.valorAlvo = valorAlvo;

    }

    public void verificarCotacao() {
        Cotacao cotacao = cotacaoClient.buscarDolar();
        boolean estaAbaixo = cotacao.bid().compareTo(valorAlvo) <= 0;

        log.info("Dólar a {} (alvo {}), abaixo do alvo: {}", cotacao.bid(), valorAlvo, estaAbaixo);

        if (estaAbaixo && !abaixoDoAlvo) {
            telegramClient.enviarMensagem(montarMensagem(cotacao));
            abaixoDoAlvo = true;
        } else if (!estaAbaixo) {
            abaixoDoAlvo = false;
        }

    }

    private String montarMensagem (Cotacao cotacao) {

        return String.format(PT_BR,
                "Dólar no alvo!%nCotação: R$ %.4f%nAlvo: R$ %.2f%nAtualizado em: %s",
                cotacao.bid(), valorAlvo, cotacao.createDate());
    }


}
