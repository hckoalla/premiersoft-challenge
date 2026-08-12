package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.repositories.CaminhaoRepository;
import com.serasa.desafio.repositories.FilialRepository;
import com.serasa.desafio.repositories.TipoGraoRepository;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransacaoTransporteRepositoryIT {

    @Autowired
    private TransacaoTransporteRepository transacaoRepository;

    @Autowired
    private CaminhaoRepository caminhaoRepository;

    @Autowired
    private TipoGraoRepository tipoGraoRepository;

    @Autowired
    private FilialRepository filialRepository;

    @Test
    void encontraTransacaoAbertaPelaPlaca() {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("ABC1D23"));
        TipoGrao tipoGrao = tipoGraoRepository.save(new TipoGrao("Soja", 180.50));
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        transacaoRepository.save(new TransacaoTransporte(caminhao, tipoGrao, filial));

        Optional<TransacaoTransporte> encontrada = transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull("ABC1D23");

        assertThat(encontrada).isPresent();
    }

    @Test
    void naoEncontraTransacaoFechadaPelaPlaca() {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("ABC1D23"));
        TipoGrao tipoGrao = tipoGraoRepository.save(new TipoGrao("Soja", 180.50));
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        transacao.fechar();
        transacaoRepository.save(transacao);

        Optional<TransacaoTransporte> encontrada = transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull("ABC1D23");

        assertThat(encontrada).isEmpty();
    }

    @Test
    void existsByCaminhaoAndDataHoraFimIsNullDetectaTransacaoAberta() {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("ABC1D23"));
        TipoGrao tipoGrao = tipoGraoRepository.save(new TipoGrao("Soja", 180.50));
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        transacaoRepository.save(new TransacaoTransporte(caminhao, tipoGrao, filial));

        assertThat(transacaoRepository.existsByCaminhaoAndDataHoraFimIsNull(caminhao)).isTrue();
    }
}
