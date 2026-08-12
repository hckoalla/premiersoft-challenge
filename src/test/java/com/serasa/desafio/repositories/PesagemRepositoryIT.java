package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.Pesagem;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PesagemRepositoryIT {

    @Autowired
    private PesagemRepository pesagemRepository;

    @Autowired
    private FilialRepository filialRepository;

    @Autowired
    private CaminhaoRepository caminhaoRepository;

    @Autowired
    private TipoGraoRepository tipoGraoRepository;

    @Autowired
    private TransacaoTransporteRepository transacaoTransporteRepository;

    @Autowired
    private BalancaRepository balancaRepository;

    private Pesagem criarPesagem(TipoGrao tipoGrao, Filial filial, String placa, String codigoBalanca,
                                  double pesoLiquido, double custo) {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao(placa));
        Balanca balanca = balancaRepository.save(new Balanca(codigoBalanca, 500.0, filial));
        TransacaoTransporte transacao = transacaoTransporteRepository.save(
            new TransacaoTransporte(caminhao, tipoGrao, filial));
        return pesagemRepository.save(new Pesagem(
            transacao, balanca, pesoLiquido + 500.0, 500.0, pesoLiquido, Instant.now(), custo));
    }

    @Test
    void agregaSomaDePesoLiquidoECustoPorTipoDeGrao() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja", 180.0));
        TipoGrao milho = tipoGraoRepository.save(new TipoGrao("Milho", 100.0));

        criarPesagem(soja, filial, "AAA1111", "BAL-A1", 1000.0, 180.0);
        criarPesagem(soja, filial, "AAA2222", "BAL-A2", 500.0, 90.0);
        criarPesagem(milho, filial, "AAA3333", "BAL-A3", 2000.0, 200.0);

        List<AgregadoPesagemPorTipoGrao> agregados = pesagemRepository.agregarPorTipoGrao();

        AgregadoPesagemPorTipoGrao agregadoSoja = agregados.stream()
            .filter(a -> a.tipoGraoId().equals(soja.getId()))
            .findFirst().orElseThrow();
        assertThat(agregadoSoja.somaPesoLiquido()).isEqualTo(1500.0);
        assertThat(agregadoSoja.somaCustoDaCarga()).isEqualTo(270.0);

        AgregadoPesagemPorTipoGrao agregadoMilho = agregados.stream()
            .filter(a -> a.tipoGraoId().equals(milho.getId()))
            .findFirst().orElseThrow();
        assertThat(agregadoMilho.somaPesoLiquido()).isEqualTo(2000.0);
    }

    @Test
    void tipoDeGraoSemPesagemNaoAparaceNaAgregacao() {
        TipoGrao semPesagem = tipoGraoRepository.save(new TipoGrao("Arroz", 90.0));

        List<AgregadoPesagemPorTipoGrao> agregados = pesagemRepository.agregarPorTipoGrao();

        assertThat(agregados).noneMatch(a -> a.tipoGraoId().equals(semPesagem.getId()));
    }
}
