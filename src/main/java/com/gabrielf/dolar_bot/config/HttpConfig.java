package com.gabrielf.dolar_bot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class HttpConfig {


    @Bean
    public RestClient awesomeApiRestClient(RestClient.Builder builder,
                                           @Value("${awesomeapi.base-url}") String baseUrl) {
        return criarRestClient(builder, baseUrl);
    }

    @Bean
    public RestClient telegramRestClient(RestClient.Builder builder,
                                         @Value("${telegram.base-url}") String baseUrl) {
        return criarRestClient(builder, baseUrl);
    }

    private RestClient criarRestClient(RestClient.Builder builder, String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

}
