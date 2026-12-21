package com.gabrielf.dolar_bot.exception;

public class CotacaoIndisponivelException extends RuntimeException {

    public CotacaoIndisponivelException(String mensagem) {
        super(mensagem);

    }

    public CotacaoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);

    }
}
