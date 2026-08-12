package com.serasa.desafio.cadastros;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TipoGraoService {

    private final TipoGraoRepository tipoGraoRepository;

    public TipoGraoService(TipoGraoRepository tipoGraoRepository) {
        this.tipoGraoRepository = tipoGraoRepository;
    }

    public TipoGrao criar(String nome, Double precoCompraPorTonelada) {
        return tipoGraoRepository.save(new TipoGrao(nome, precoCompraPorTonelada));
    }

    public List<TipoGrao> listar() {
        return tipoGraoRepository.findAll();
    }

    public TipoGrao buscarPorId(Long id) {
        return tipoGraoRepository.findById(id)
            .orElseThrow(() -> new TipoGraoNaoEncontradoException("Tipo de grão " + id + " não encontrado"));
    }

    public TipoGrao atualizar(Long id, String nome, Double precoCompraPorTonelada) {
        TipoGrao tipoGrao = buscarPorId(id);
        tipoGrao.atualizar(nome, precoCompraPorTonelada);
        return tipoGraoRepository.save(tipoGrao);
    }

    public void remover(Long id) {
        tipoGraoRepository.delete(buscarPorId(id));
    }
}
