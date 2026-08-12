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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Roda contra o MariaDB real do docker-compose, não Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn test`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BalancaRepositoryIT {

    @Autowired
    private BalancaRepository balancaRepository;

    @Autowired
    private FilialRepository filialRepository;

    @Test
    void salvaEBuscaPorCodigo() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        balancaRepository.save(new Balanca("BAL-01", 500.0, filial));

        Optional<Balanca> encontrada = balancaRepository.findByCodigo("BAL-01");

        assertThat(encontrada).isPresent();
        assertThat(encontrada.get().getTara()).isEqualTo(500.0);
        assertThat(encontrada.get().getToken()).isNotBlank();
    }

    @Test
    void naoPermiteCodigoDuplicado() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        balancaRepository.saveAndFlush(new Balanca("BAL-01", 500.0, filial));

        assertThatThrownBy(() -> balancaRepository.saveAndFlush(new Balanca("BAL-01", 300.0, filial)))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void naoPermiteBalancaSemFilial() {
        Balanca semFilial = new Balanca("BAL-02", 500.0, null);

        assertThatThrownBy(() -> balancaRepository.saveAndFlush(semFilial))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void buscaPorToken() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        Balanca balanca = balancaRepository.save(new Balanca("BAL-TOKEN", 500.0, filial));

        Optional<Balanca> encontrada = balancaRepository.findByToken(balanca.getToken());

        assertThat(encontrada).isPresent();
        assertThat(encontrada.get().getCodigo()).isEqualTo("BAL-TOKEN");
    }

    @Test
    void naoEncontraPorTokenInexistente() {
        Optional<Balanca> encontrada = balancaRepository.findByToken("token-que-nao-existe");

        assertThat(encontrada).isEmpty();
    }
}
