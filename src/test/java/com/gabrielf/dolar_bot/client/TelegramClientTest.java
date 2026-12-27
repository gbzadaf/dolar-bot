package com.gabrielf.dolar_bot.client;

import com.gabrielf.dolar_bot.exception.NotificacaoFalhouException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;


public class TelegramClientTest {

    private static final String TOKEN = "TOKEN_FALSO_123";

    private MockRestServiceServer server;
    private TelegramClient client;


    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new TelegramClient(builder.build(), TOKEN, "999");

    }

    @Test
    void deveEnviarMensagemComChatIdETexto() {
        server.expect(requestTo("http://localhost/bot" + TOKEN + "/sendMessage"))
                .andExpect(method(POST))
                .andExpect(jsonPath("$.chat_id").value("999"))
                .andExpect(jsonPath("$.text").value("Dólar abaixo do alvo"))
                .andRespond(withSuccess());

        client.enviarMensagem("Dólar abaixo do alvo");

        server.verify();

    }

    @Test
    void deveLancarExcecaoSemVazarTokenQuandoTelegramFalha() {
        server.expect(requestTo("http://localhost/bot" + TOKEN + "/sendMessage"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.enviarMensagem("oi"))
                .isInstanceOf(NotificacaoFalhouException.class)
                .message().doesNotContain(TOKEN);

    }
}
