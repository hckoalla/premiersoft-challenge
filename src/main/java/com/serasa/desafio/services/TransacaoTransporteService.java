package com.serasa.desafio.services;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import com.serasa.desafio.exceptions.TransacaoFechadaException;
import com.serasa.desafio.exceptions.TransacaoJaAbertaException;
import com.serasa.desafio.exceptions.TransacaoTransporteNaoEncontradaException;
import com.serasa.desafio.repositories.CaminhaoRepository;
import com.serasa.desafio.repositories.FilialRepository;
import com.serasa.desafio.repositories.TipoGraoRepository;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransacaoTransporteService {

    private final TransacaoTransporteRepository transacaoRepository;
    private final CaminhaoRepository caminhaoRepository;
    private final TipoGraoRepository tipoGraoRepository;
    private final FilialRepository filialRepository;

    public TransacaoTransporteService(
        TransacaoTransporteRepository transacaoRepository,
        CaminhaoRepository caminhaoRepository,
        TipoGraoRepository tipoGraoRepository,
        FilialRepository filialRepository
    ) {
        this.transacaoRepository = transacaoRepository;
        this.caminhaoRepository = caminhaoRepository;
        this.tipoGraoRepository = tipoGraoRepository;
        this.filialRepository = filialRepository;
    }

    public TransacaoTransporte criar(Long caminhaoId, Long tipoGraoId, Long filialId) {
        Caminhao caminhao = resolverCaminhao(caminhaoId);
        TipoGrao tipoGrao = resolverTipoGrao(tipoGraoId);
        Filial filial = resolverFilial(filialId);

        if (transacaoRepository.existsByCaminhaoAndDataHoraFimIsNull(caminhao)) {
            throw new TransacaoJaAbertaException(
                "Caminhão " + caminhao.getPlaca() + " já tem uma transação de transporte em aberto");
        }

        return transacaoRepository.save(new TransacaoTransporte(caminhao, tipoGrao, filial));
    }

    public List<TransacaoTransporte> listar(Boolean aberta) {
        if (aberta == null) {
            return transacaoRepository.findAll();
        }
        return aberta ? transacaoRepository.findByDataHoraFimIsNull() : transacaoRepository.findByDataHoraFimIsNotNull();
    }

    public TransacaoTransporte buscarPorId(Long id) {
        return transacaoRepository.findById(id)
            .orElseThrow(() -> new TransacaoTransporteNaoEncontradaException("Transação de transporte " + id + " não encontrada"));
    }

    public TransacaoTransporte atualizar(Long id, Long caminhaoId, Long tipoGraoId, Long filialId) {
        TransacaoTransporte transacao = buscarPorId(id);
        if (transacao.isFechada()) {
            throw new TransacaoFechadaException("Transação " + id + " já está fechada e não pode ser editada");
        }

        Caminhao caminhao = resolverCaminhao(caminhaoId);
        TipoGrao tipoGrao = resolverTipoGrao(tipoGraoId);
        Filial filial = resolverFilial(filialId);

        transacao.atualizar(caminhao, tipoGrao, filial);
        return transacaoRepository.save(transacao);
    }

    public void remover(Long id) {
        TransacaoTransporte transacao = buscarPorId(id);
        if (transacao.isFechada()) {
            throw new TransacaoFechadaException("Transação " + id + " já está fechada e não pode ser removida");
        }
        transacaoRepository.delete(transacao);
    }

    private Caminhao resolverCaminhao(Long id) {
        return caminhaoRepository.findById(id)
            .orElseThrow(() -> new ReferenciaInvalidaException("Caminhão " + id + " não encontrado"));
    }

    private TipoGrao resolverTipoGrao(Long id) {
        return tipoGraoRepository.findById(id)
            .orElseThrow(() -> new ReferenciaInvalidaException("Tipo de grão " + id + " não encontrado"));
    }

    private Filial resolverFilial(Long id) {
        return filialRepository.findById(id)
            .orElseThrow(() -> new ReferenciaInvalidaException("Filial " + id + " não encontrada"));
    }
}
