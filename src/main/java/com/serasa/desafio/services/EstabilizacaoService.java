package com.serasa.desafio.services;

import com.serasa.desafio.services.dto.PesagemEstabilizadaDto;
import com.serasa.desafio.enums.StatusBalanca;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EstabilizacaoService {

    private static final double PESO_MINIMO_PRESENCA_KG = 50.0;
    private static final double LIMITE_DESVIO_PADRAO_KG = 2.0;

    private final Map<String, SessaoBalanca> sessoes = new ConcurrentHashMap<>();
    private final PesagemEstabilizadaListener listener;

    public EstabilizacaoService(PesagemEstabilizadaListener listener) {
        this.listener = listener;
    }

    public void processarLeitura(String idBalanca, String placa, double peso) {
        SessaoBalanca sessao = sessoes.computeIfAbsent(idBalanca, id -> new SessaoBalanca());

        synchronized (sessao) {
            if (peso < PESO_MINIMO_PRESENCA_KG) {
                if (sessao.getStatus() == StatusBalanca.ESTAVEL) {
                    sessao.reiniciar();
                }
                return;
            }

            if (sessao.getStatus() == StatusBalanca.ESTAVEL) {
                return;
            }

            sessao.setPlaca(placa);
            sessao.setStatus(StatusBalanca.RASTREANDO);
            sessao.adicionar(peso);

            if (sessao.janelaCompleta() && sessao.desvioPadrao() <= LIMITE_DESVIO_PADRAO_KG) {
                sessao.setStatus(StatusBalanca.ESTAVEL);
                listener.aoEstabilizar(new PesagemEstabilizadaDto(idBalanca, sessao.getPlaca(), sessao.media(), Instant.now()));
            }
        }
    }
}
