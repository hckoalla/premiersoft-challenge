package com.serasa.desafio.exceptions;

public class TransacaoJaAbertaException extends RuntimeException {

    public TransacaoJaAbertaException(String message) {
        super(message);
    }
}
