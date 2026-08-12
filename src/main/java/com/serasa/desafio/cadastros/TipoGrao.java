package com.serasa.desafio.cadastros;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class TipoGrao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private Double precoCompraPorTonelada;

    protected TipoGrao() {
    }

    public TipoGrao(String nome, Double precoCompraPorTonelada) {
        this.nome = nome;
        this.precoCompraPorTonelada = precoCompraPorTonelada;
    }

    public void atualizar(String nome, Double precoCompraPorTonelada) {
        this.nome = nome;
        this.precoCompraPorTonelada = precoCompraPorTonelada;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Double getPrecoCompraPorTonelada() {
        return precoCompraPorTonelada;
    }
}
