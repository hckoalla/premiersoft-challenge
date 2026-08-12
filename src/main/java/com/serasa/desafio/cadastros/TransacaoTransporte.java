package com.serasa.desafio.cadastros;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.Instant;

@Entity
public class TransacaoTransporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "caminhao_id", nullable = false)
    private Caminhao caminhao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_grao_id", nullable = false)
    private TipoGrao tipoGrao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "filial_id", nullable = false)
    private Filial filial;

    @Column(nullable = false)
    private Instant dataHoraInicio;

    private Instant dataHoraFim;

    protected TransacaoTransporte() {
    }

    public TransacaoTransporte(Caminhao caminhao, TipoGrao tipoGrao, Filial filial) {
        this.caminhao = caminhao;
        this.tipoGrao = tipoGrao;
        this.filial = filial;
        this.dataHoraInicio = Instant.now();
    }

    public void atualizar(Caminhao caminhao, TipoGrao tipoGrao, Filial filial) {
        this.caminhao = caminhao;
        this.tipoGrao = tipoGrao;
        this.filial = filial;
    }

    public void fechar() {
        this.dataHoraFim = Instant.now();
    }

    public boolean isFechada() {
        return dataHoraFim != null;
    }

    public Long getId() {
        return id;
    }

    public Caminhao getCaminhao() {
        return caminhao;
    }

    public TipoGrao getTipoGrao() {
        return tipoGrao;
    }

    public Filial getFilial() {
        return filial;
    }

    public Instant getDataHoraInicio() {
        return dataHoraInicio;
    }

    public Instant getDataHoraFim() {
        return dataHoraFim;
    }
}
