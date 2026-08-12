package com.serasa.desafio.core;

import com.serasa.desafio.core.enums.StatusBalanca;

import java.util.ArrayDeque;
import java.util.Deque;

class SessaoBalanca {

    private static final int TAMANHO_JANELA = 20;

    private final Deque<Double> janela = new ArrayDeque<>(TAMANHO_JANELA);
    private String placa;
    private StatusBalanca status = StatusBalanca.OCIOSA;

    void adicionar(double peso) {
        if (janela.size() == TAMANHO_JANELA) janela.pollFirst();
        janela.addLast(peso);
    }

    boolean janelaCompleta() {
        return janela.size() == TAMANHO_JANELA;
    }

    double desvioPadrao() {
        double media = media();
        double variancia = janela.stream().mapToDouble(p -> Math.pow(p - media, 2)).average().orElse(0);
        return Math.sqrt(variancia);
    }

    double media() {
        return janela.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    void reiniciar() {
        janela.clear();
        placa = null;
        status = StatusBalanca.OCIOSA;
    }

    String getPlaca() { return placa; }
    void setPlaca(String placa) { this.placa = placa; }
    StatusBalanca getStatus() { return status; }
    void setStatus(StatusBalanca status) { this.status = status; }
}
