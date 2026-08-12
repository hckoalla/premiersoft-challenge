package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.repositories.TipoGraoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TipoGraoRepositoryIT {

    @Autowired
    private TipoGraoRepository tipoGraoRepository;

    @Test
    void salvaEBuscaPorId() {
        TipoGrao salvo = tipoGraoRepository.save(new TipoGrao("Soja", 180.50));

        TipoGrao encontrado = tipoGraoRepository.findById(salvo.getId()).orElseThrow();

        assertThat(encontrado.getNome()).isEqualTo("Soja");
        assertThat(encontrado.getPrecoCompraPorTonelada()).isEqualTo(180.50);
    }
}
