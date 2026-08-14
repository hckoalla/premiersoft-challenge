package com.serasa.desafio.services;

import com.serasa.desafio.entities.Pesagem;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
import com.serasa.desafio.services.dto.PesagemRastreabilidadeDto;
import com.serasa.desafio.services.dto.RelatorioRastreabilidadeCaminhaoDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RelatorioRastreabilidadeCaminhaoService {

    private final TransacaoTransporteRepository transacaoTransporteRepository;
    private final PesagemRepository pesagemRepository;

    public RelatorioRastreabilidadeCaminhaoService(
        TransacaoTransporteRepository transacaoTransporteRepository,
        PesagemRepository pesagemRepository
    ) {
        this.transacaoTransporteRepository = transacaoTransporteRepository;
        this.pesagemRepository = pesagemRepository;
    }

    public List<RelatorioRastreabilidadeCaminhaoDto> gerar(String placa) {
        List<TransacaoTransporte> transacoes = transacaoTransporteRepository
            .findByCaminhao_PlacaOrderByDataHoraInicioAsc(placa);
        if (transacoes.isEmpty()) {
            return List.of();
        }

        List<Long> transacaoIds = transacoes.stream().map(TransacaoTransporte::getId).toList();
        Map<Long, Pesagem> pesagensPorTransacao = pesagemRepository.findByTransacaoTransporte_IdIn(transacaoIds)
            .stream()
            .collect(Collectors.toMap(pesagem -> pesagem.getTransacaoTransporte().getId(), pesagem -> pesagem));

        return transacoes.stream()
            .map(transacao -> montar(transacao, pesagensPorTransacao.get(transacao.getId())))
            .toList();
    }

    private RelatorioRastreabilidadeCaminhaoDto montar(TransacaoTransporte transacao, Pesagem pesagem) {
        return new RelatorioRastreabilidadeCaminhaoDto(
            transacao.getTipoGrao().getNome(),
            transacao.getFilial().getNome(),
            transacao.getDataHoraInicio(),
            transacao.getDataHoraFim(),
            pesagem == null ? null : new PesagemRastreabilidadeDto(
                pesagem.getPesoBrutoEstabilizado(),
                pesagem.getTara(),
                pesagem.getPesoLiquido(),
                pesagem.getCustoDaCarga())
        );
    }
}
