package com.serasa.desafio.pesagem;

import com.serasa.desafio.cadastros.Balanca;
import com.serasa.desafio.cadastros.TransacaoTransporte;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.time.Instant;

@Entity
public class Pesagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "transacao_transporte_id", nullable = false, unique = true)
    private TransacaoTransporte transacaoTransporte;

    @ManyToOne(optional = false)
    @JoinColumn(name = "balanca_id", nullable = false)
    private Balanca balanca;

    @Column(nullable = false)
    private Double pesoBrutoEstabilizado;

    @Column(nullable = false)
    private Double tara;

    @Column(nullable = false)
    private Double pesoLiquido;

    @Column(nullable = false)
    private Instant dataHora;

    @Column(nullable = false)
    private Double custoDaCarga;

    protected Pesagem() {
    }

    public Pesagem(
        TransacaoTransporte transacaoTransporte,
        Balanca balanca,
        Double pesoBrutoEstabilizado,
        Double tara,
        Double pesoLiquido,
        Instant dataHora,
        Double custoDaCarga
    ) {
        this.transacaoTransporte = transacaoTransporte;
        this.balanca = balanca;
        this.pesoBrutoEstabilizado = pesoBrutoEstabilizado;
        this.tara = tara;
        this.pesoLiquido = pesoLiquido;
        this.dataHora = dataHora;
        this.custoDaCarga = custoDaCarga;
    }

    public Long getId() {
        return id;
    }

    public TransacaoTransporte getTransacaoTransporte() {
        return transacaoTransporte;
    }

    public Balanca getBalanca() {
        return balanca;
    }

    public Double getPesoBrutoEstabilizado() {
        return pesoBrutoEstabilizado;
    }

    public Double getTara() {
        return tara;
    }

    public Double getPesoLiquido() {
        return pesoLiquido;
    }

    public Instant getDataHora() {
        return dataHora;
    }

    public Double getCustoDaCarga() {
        return custoDaCarga;
    }
}
