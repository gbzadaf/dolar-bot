package com.gabrielf.dolar_bot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Cotacao(
        BigDecimal bid,

        BigDecimal ask,

        @JsonProperty("create_date")
        String createDate
) {
}
