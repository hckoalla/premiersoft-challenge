package com.serasa.desafio.core;

import com.serasa.desafio.core.dto.PesagemEstabilizadaDto;
import com.serasa.desafio.core.enums.StatusBalanca;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EstabilizacaoService {

    private static final Logger log = LoggerFactory.getLogger(EstabilizacaoService.class);

    private static final double PESO_MINIMO_PRESENCA_KG = 50.0;
    private static final double LIMITE_DESVIO_PADRAO_KG = 2.0;

    private final Map<String, SessaoBalanca> sessoes = new ConcurrentHashMap<>();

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
                aoEstabilizar(new PesagemEstabilizadaDto(idBalanca, sessao.getPlaca(), sessao.media(), Instant.now()));
            }
        }
    }

    private void aoEstabilizar(PesagemEstabilizadaDto pesagem) {
        log.info("Peso estabilizado: balanca={} placa={} pesoBruto={}kg em {}",
            pesagem.idBalanca(), pesagem.placa(), pesagem.pesoBruto(), pesagem.dataHora());
    }
}
