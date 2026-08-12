package com.serasa.desafio.services;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.exceptions.CaminhaoNaoEncontradoException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import com.serasa.desafio.repositories.CaminhaoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CaminhaoService {

    private final CaminhaoRepository caminhaoRepository;

    public CaminhaoService(CaminhaoRepository caminhaoRepository) {
        this.caminhaoRepository = caminhaoRepository;
    }

    public Caminhao criar(String placa) {
        if (caminhaoRepository.existsByPlaca(placa)) {
            throw new CodigoDuplicadoException("Já existe um caminhão com a placa '" + placa + "'");
        }
        return caminhaoRepository.save(new Caminhao(placa));
    }

    public List<Caminhao> listar() {
        return caminhaoRepository.findAll();
    }

    public Caminhao buscarPorId(Long id) {
        return caminhaoRepository.findById(id)
            .orElseThrow(() -> new CaminhaoNaoEncontradoException("Caminhão " + id + " não encontrado"));
    }

    public Caminhao atualizar(Long id, String placa) {
        Caminhao caminhao = buscarPorId(id);

        caminhaoRepository.findByPlaca(placa)
            .filter(outro -> !outro.getId().equals(id))
            .ifPresent(outro -> {
                throw new CodigoDuplicadoException("Já existe um caminhão com a placa '" + placa + "'");
            });

        caminhao.atualizar(placa);
        return caminhaoRepository.save(caminhao);
    }

    public void remover(Long id) {
        caminhaoRepository.delete(buscarPorId(id));
    }
}
