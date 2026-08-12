package com.serasa.desafio.cadastros;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Caminhao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String placa;

    protected Caminhao() {
    }

    public Caminhao(String placa) {
        this.placa = placa;
    }

    public void atualizar(String placa) {
        this.placa = placa;
    }

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }
}
