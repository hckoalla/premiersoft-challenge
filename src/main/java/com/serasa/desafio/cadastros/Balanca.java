package com.serasa.desafio.cadastros;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.UUID;

@Entity
public class Balanca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String codigo;

    @Column(nullable = false)
    private Double tara;

    @Column(unique = true, nullable = false)
    private String token;

    @ManyToOne(optional = false)
    @JoinColumn(name = "filial_id", nullable = false)
    private Filial filial;

    protected Balanca() {
    }

    public Balanca(String codigo, Double tara, Filial filial) {
        this.codigo = codigo;
        this.tara = tara;
        this.filial = filial;
        this.token = UUID.randomUUID().toString();
    }

    public void atualizar(String codigo, Double tara, Filial filial) {
        this.codigo = codigo;
        this.tara = tara;
        this.filial = filial;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Double getTara() {
        return tara;
    }

    public String getToken() {
        return token;
    }

    public Filial getFilial() {
        return filial;
    }
}
