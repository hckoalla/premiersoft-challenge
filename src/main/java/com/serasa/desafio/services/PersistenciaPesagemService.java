package com.serasa.desafio.services;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Pesagem;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.repositories.BalancaRepository;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
import com.serasa.desafio.services.dto.PesagemEstabilizadaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PersistenciaPesagemService implements PesagemEstabilizadaListener {

    private static final Logger log = LoggerFactory.getLogger(PersistenciaPesagemService.class);

    private final PesagemRepository pesagemRepository;
    private final BalancaRepository balancaRepository;
    private final TransacaoTransporteRepository transacaoRepository;

    public PersistenciaPesagemService(
        PesagemRepository pesagemRepository,
        BalancaRepository balancaRepository,
        TransacaoTransporteRepository transacaoRepository
    ) {
        this.pesagemRepository = pesagemRepository;
        this.balancaRepository = balancaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    @Override
    @Transactional
    public void aoEstabilizar(PesagemEstabilizadaDto evento) {
        Optional<Balanca> balancaOpt = balancaRepository.findByCodigo(evento.idBalanca());
        if (balancaOpt.isEmpty()) {
            log.warn("Pesagem ignorada: balança com código '{}' não cadastrada", evento.idBalanca());
            return;
        }

        Optional<TransacaoTransporte> transacaoOpt =
            transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull(evento.placa());
        if (transacaoOpt.isEmpty()) {
            log.warn("Pesagem ignorada: nenhuma transação de transporte aberta para a placa '{}'", evento.placa());
            return;
        }

        Balanca balanca = balancaOpt.get();
        TransacaoTransporte transacao = transacaoOpt.get();

        double tara = balanca.getTara();
        double pesoLiquido = evento.pesoBruto() - tara;
        double custoDaCarga = (pesoLiquido / 1000) * transacao.getTipoGrao().getPrecoCompraPorTonelada();

        pesagemRepository.save(new Pesagem(
            transacao, balanca, evento.pesoBruto(), tara, pesoLiquido, evento.dataHora(), custoDaCarga));

        transacao.fechar();
        transacaoRepository.save(transacao);
    }
}
