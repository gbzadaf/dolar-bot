package com.gabrielf.dolar_bot.client;

import com.gabrielf.dolar_bot.exception.NotificacaoFalhouException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class TelegramClient {

    private final RestClient restClient;
    private final String token;
    private final String chatId;

    public TelegramClient(@Qualifier(("telegramRestClient")) RestClient restClient,
                          @Value("${telegram.token}") String token,
                          @Value("${telegram.chat-id}") String chatId) {
        this.restClient = restClient;
        this.token = token;
        this.chatId = chatId;

    }

    public void enviarMensagem(String texto) {
        try {
            restClient.post()
                    .uri("/bot{token}/sendMessage", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("chat_id", chatId, "text", texto))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new NotificacaoFalhouException(
                    "Telegram respondeu com status " + e.getStatusCode().value()
                            + ": " + e.getResponseBodyAsString());


        } catch (RestClientException e) {
            throw new NotificacaoFalhouException(
                    "Falha de comunicação com o Telegram (" + e.getClass().getSimpleName() + ")");

        }
    }

}

