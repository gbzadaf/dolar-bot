package com.gabrielf.dolar_bot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MensagemTelegram(

        @JsonProperty("chat_id")
        String chatId,

        String texto
) {
}
