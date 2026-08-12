package com.serasa.desafio.services;

class CalculadoraMargem {

    private static final double MARGEM_MAXIMA = 0.20;
    private static final double MARGEM_MINIMA = 0.05;
    private static final double MARGEM_PADRAO = 0.125;

    double calcular(double quantidadeDisponivel, double quantidadeMinima, double quantidadeMaxima) {
        if (quantidadeMaxima == quantidadeMinima) {
            return MARGEM_PADRAO;
        }
        double proporcao = (quantidadeDisponivel - quantidadeMinima) / (quantidadeMaxima - quantidadeMinima);
        return MARGEM_MAXIMA - proporcao * (MARGEM_MAXIMA - MARGEM_MINIMA);
    }
}
