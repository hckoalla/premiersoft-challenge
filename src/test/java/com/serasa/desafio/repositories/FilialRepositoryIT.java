package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.repositories.BalancaRepository;
import com.serasa.desafio.repositories.FilialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FilialRepositoryIT {

    @Autowired
    private FilialRepository filialRepository;

    @Autowired
    private BalancaRepository balancaRepository;

    @Test
    void salvaEBuscaPorId() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));

        Filial encontrada = filialRepository.findById(filial.getId()).orElseThrow();

        assertThat(encontrada.getNome()).isEqualTo("Matriz");
        assertThat(encontrada.getCidade()).isEqualTo("Sao Paulo");
        assertThat(encontrada.getUf()).isEqualTo("SP");
    }

    @Test
    void naoPermiteRemoverFilialReferenciadaPorBalanca() {
        Filial filial = filialRepository.saveAndFlush(new Filial("Matriz", "Sao Paulo", "SP"));
        balancaRepository.saveAndFlush(new Balanca("BAL-01", 500.0, filial));

        assertThatThrownBy(() -> {
            filialRepository.delete(filial);
            filialRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void permiteRemoverFilialSemReferencia() {
        Filial filial = filialRepository.saveAndFlush(new Filial("Matriz", "Sao Paulo", "SP"));

        filialRepository.delete(filial);
        filialRepository.flush();

        assertThat(filialRepository.findById(filial.getId())).isEmpty();
    }
}
