package com.gabrielf.dolar_bot.dto;


import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class RespostaCotacaoTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void deveLerJsonDaAwesomeApi() throws Exception {
        String json = """
                {
                  "USDBRL": {
                    "code": "USD",
                    "codein": "BRL",
                    "name": "Dólar Americano/Real Brasileiro",
                    "high": "5.37",
                    "low": "5.2257",
                    "bid": "5.2279",
                    "ask": "5.2285",
                    "create_date": "2020-06-02 11:55:53"
                  }
                }
                """;

        RespostaCotacao resposta = mapper.readValue(json, RespostaCotacao.class);

        assertThat(resposta.usdbrl().bid()).isEqualByComparingTo(new BigDecimal("5.2279"));
        assertThat(resposta.usdbrl().ask()).isEqualByComparingTo(new BigDecimal("5.2285"));
        assertThat(resposta.usdbrl().createDate()).isEqualTo("2020-06-02 11:55:53");

    }
}
