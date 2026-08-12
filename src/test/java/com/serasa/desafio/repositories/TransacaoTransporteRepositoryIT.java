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
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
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

    @Test
    void listaTransacoesDoCaminhaoOrdenadasPorDataHoraInicio() {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("RAS1111"));
        Caminhao outroCaminhao = caminhaoRepository.save(new Caminhao("RAS2222"));
        TipoGrao tipoGrao = tipoGraoRepository.save(new TipoGrao("Soja Rastreabilidade", 180.50));
        Filial filial = filialRepository.save(new Filial("Matriz Rastreabilidade", "Sao Paulo", "SP"));

        TransacaoTransporte maisRecente = new TransacaoTransporte(caminhao, tipoGrao, filial);
        ReflectionTestUtils.setField(maisRecente, "dataHoraInicio", Instant.parse("2026-02-01T00:00:00Z"));
        transacaoRepository.save(maisRecente);

        TransacaoTransporte maisAntiga = new TransacaoTransporte(caminhao, tipoGrao, filial);
        ReflectionTestUtils.setField(maisAntiga, "dataHoraInicio", Instant.parse("2026-01-01T00:00:00Z"));
        transacaoRepository.save(maisAntiga);

        transacaoRepository.save(new TransacaoTransporte(outroCaminhao, tipoGrao, filial));

        List<TransacaoTransporte> historico = transacaoRepository
            .findByCaminhao_PlacaOrderByDataHoraInicioAsc("RAS1111");

        assertThat(historico).hasSize(2);
        assertThat(historico.get(0).getDataHoraInicio()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
        assertThat(historico.get(1).getDataHoraInicio()).isEqualTo(Instant.parse("2026-02-01T00:00:00Z"));
    }

    @Test
    void caminhaoSemTransacaoRetornaListaVazia() {
        List<TransacaoTransporte> historico = transacaoRepository
            .findByCaminhao_PlacaOrderByDataHoraInicioAsc("NAO-EXISTE");

        assertThat(historico).isEmpty();
    }
}
