package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.repositories.CaminhaoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CaminhaoRepositoryIT {

    @Autowired
    private CaminhaoRepository caminhaoRepository;

    @Test
    void salvaEBuscaPorPlaca() {
        caminhaoRepository.save(new Caminhao("ABC1D23"));

        Optional<Caminhao> encontrado = caminhaoRepository.findByPlaca("ABC1D23");

        assertThat(encontrado).isPresent();
    }

    @Test
    void naoPermitePlacaDuplicada() {
        caminhaoRepository.saveAndFlush(new Caminhao("ABC1D23"));

        assertThatThrownBy(() -> caminhaoRepository.saveAndFlush(new Caminhao("ABC1D23")))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
