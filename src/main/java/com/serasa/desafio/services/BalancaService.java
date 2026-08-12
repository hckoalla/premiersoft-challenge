package com.serasa.desafio.services;

import com.serasa.desafio.repositories.BalancaRepository;
import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.BalancaNaoEncontradaException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import com.serasa.desafio.repositories.FilialRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BalancaService {

    private final BalancaRepository balancaRepository;
    private final FilialRepository filialRepository;

    public BalancaService(BalancaRepository balancaRepository, FilialRepository filialRepository) {
        this.balancaRepository = balancaRepository;
        this.filialRepository = filialRepository;
    }

    public Balanca criar(String codigo, Double tara, Long filialId) {
        if (balancaRepository.existsByCodigo(codigo)) {
            throw new CodigoDuplicadoException("Já existe uma balança com o código '" + codigo + "'");
        }
        Filial filial = resolverFilial(filialId);
        return balancaRepository.save(new Balanca(codigo, tara, filial));
    }

    public List<Balanca> listar() {
        return balancaRepository.findAll();
    }

    public Balanca buscarPorId(Long id) {
        return balancaRepository.findById(id)
            .orElseThrow(() -> new BalancaNaoEncontradaException("Balança " + id + " não encontrada"));
    }

    public Balanca atualizar(Long id, String codigo, Double tara, Long filialId) {
        Balanca balanca = buscarPorId(id);

        balancaRepository.findByCodigo(codigo)
            .filter(outra -> !outra.getId().equals(id))
            .ifPresent(outra -> {
                throw new CodigoDuplicadoException("Já existe uma balança com o código '" + codigo + "'");
            });

        Filial filial = resolverFilial(filialId);
        balanca.atualizar(codigo, tara, filial);
        return balancaRepository.save(balanca);
    }

    public void remover(Long id) {
        balancaRepository.delete(buscarPorId(id));
    }

    private Filial resolverFilial(Long filialId) {
        return filialRepository.findById(filialId)
            .orElseThrow(() -> new ReferenciaInvalidaException("Filial " + filialId + " não encontrada"));
    }
}
