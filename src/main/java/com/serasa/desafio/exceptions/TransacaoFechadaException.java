package com.serasa.desafio.exceptions;

public class TransacaoFechadaException extends RuntimeException {

    public TransacaoFechadaException(String message) {
        super(message);
    }
}
