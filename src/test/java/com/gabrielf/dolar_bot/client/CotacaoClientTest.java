package com.gabrielf.dolar_bot.client;

import com.gabrielf.dolar_bot.dto.Cotacao;
import com.gabrielf.dolar_bot.exception.CotacaoIndisponivelException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class CotacaoClientTest {

    private MockRestServiceServer server;
    private CotacaoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CotacaoClient(builder.build());
    }

    @Test
    void deveRetornarCotacaoQuandoApiResponde() {
        String json = """
                {"USDBRL": {"bid": "5.2279", "ask": "5.2285", "create_date": "2020-06-02 11:55:53"}}
                """;
        server.expect(requestTo("http://localhost/json/last/USD-BRL"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        Cotacao cotacao = client.buscarDolar();

        assertThat(cotacao.bid()).isEqualByComparingTo(new BigDecimal("5.2279"));
        server.verify();
    }

    @Test
    void deveLancarExcecaoQuandoApiRetornaErro() {
        server.expect(requestTo("http://localhost/json/last/USD-BRL"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.buscarDolar())
                .isInstanceOf(CotacaoIndisponivelException.class);
    }

    @Test
    void deveLancarExcecaoQuandoJsonNaoTemUsdbrl() {
        server.expect(requestTo("http://localhost/json/last/USD-BRL"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.buscarDolar())
                .isInstanceOf(CotacaoIndisponivelException.class);

    }
}
