package com.gabrielf.dolar_bot.client;


import com.gabrielf.dolar_bot.dto.Cotacao;
import com.gabrielf.dolar_bot.dto.RespostaCotacao;
import com.gabrielf.dolar_bot.exception.CotacaoIndisponivelException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CotacaoClient {

    private final RestClient restClient;

    public CotacaoClient(@Qualifier("awesomeApiRestClient") RestClient restClient) {
        this.restClient = restClient;

    }

    public Cotacao buscarDolar() {

        try {
            RespostaCotacao resposta = restClient.get()
                    .uri("/json/last/USD-BRL")
                    .retrieve()
                    .body(RespostaCotacao.class);


            if (resposta == null || resposta.usdbrl() == null) {
                throw new CotacaoIndisponivelException("Resposta da API veio vazia ou sem USDBRL");
            }
            return  resposta.usdbrl();

        } catch (RestClientException e) {
            throw new CotacaoIndisponivelException("Falha ao consultar a cotação do dólar", e);
        }
    }
}
