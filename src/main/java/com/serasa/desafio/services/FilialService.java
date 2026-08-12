package com.serasa.desafio.services;

import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.FilialEmUsoException;
import com.serasa.desafio.exceptions.FilialNaoEncontradaException;
import com.serasa.desafio.repositories.FilialRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FilialService {

    private final FilialRepository filialRepository;

    public FilialService(FilialRepository filialRepository) {
        this.filialRepository = filialRepository;
    }

    public Filial criar(String nome, String cidade, String uf) {
        return filialRepository.save(new Filial(nome, cidade, uf));
    }

    public List<Filial> listar() {
        return filialRepository.findAll();
    }

    public Filial buscarPorId(Long id) {
        return filialRepository.findById(id)
            .orElseThrow(() -> new FilialNaoEncontradaException("Filial " + id + " não encontrada"));
    }

    public Filial atualizar(Long id, String nome, String cidade, String uf) {
        Filial filial = buscarPorId(id);
        filial.atualizar(nome, cidade, uf);
        return filialRepository.save(filial);
    }

    public void remover(Long id) {
        Filial filial = buscarPorId(id);
        try {
            filialRepository.delete(filial);
            filialRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new FilialEmUsoException("Filial " + id + " está em uso e não pode ser removida");
        }
    }
}
