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
        Balanca balanca = balancaRepository.save(new Balanca(codigoBalanca, 500.0, filial));
        return criarPesagem(tipoGrao, filial, placa, balanca, pesoLiquido, custo);
    }

    private Pesagem criarPesagem(TipoGrao tipoGrao, Filial filial, String placa, Balanca balanca,
                                  double pesoLiquido, double custo) {
        Caminhao caminhao = caminhaoRepository.save(new Caminhao(placa));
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

    @Test
    void agregaVolumePorFilialEBalancaSemFiltro() {
        Filial matriz = filialRepository.save(new Filial("Matriz Volume", "Sao Paulo", "SP"));
        Filial filial2 = filialRepository.save(new Filial("Filial 2 Volume", "Campinas", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja Volume", 180.0));
        Balanca balanca = balancaRepository.save(new Balanca("BAL-V1", 500.0, matriz));

        criarPesagem(soja, matriz, "VOL1111", balanca, 1000.0, 180.0);
        criarPesagem(soja, matriz, "VOL2222", balanca, 500.0, 90.0);
        criarPesagem(soja, filial2, "VOL3333", "BAL-V2", 300.0, 54.0);

        List<AgregadoVolumePorFilialBalanca> agregados = pesagemRepository.agregarVolumePorFilialBalanca(
            null, null, null, null);

        AgregadoVolumePorFilialBalanca balancaV1 = agregados.stream()
            .filter(a -> a.balancaCodigo().equals("BAL-V1")).findFirst().orElseThrow();
        assertThat(balancaV1.pesoLiquidoTotal()).isEqualTo(1500.0);
        assertThat(balancaV1.quantidadePesagens()).isEqualTo(2L);
        assertThat(balancaV1.filialNome()).isEqualTo("Matriz Volume");

        AgregadoVolumePorFilialBalanca balancaV2 = agregados.stream()
            .filter(a -> a.balancaCodigo().equals("BAL-V2")).findFirst().orElseThrow();
        assertThat(balancaV2.pesoLiquidoTotal()).isEqualTo(300.0);
    }

    @Test
    void filtraPorFilial() {
        Filial matriz = filialRepository.save(new Filial("Matriz Filtro", "Sao Paulo", "SP"));
        Filial filial2 = filialRepository.save(new Filial("Filial 2 Filtro", "Campinas", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja Filtro", 180.0));

        criarPesagem(soja, matriz, "FIL1111", "BAL-F1", 1000.0, 180.0);
        criarPesagem(soja, filial2, "FIL2222", "BAL-F2", 300.0, 54.0);

        List<AgregadoVolumePorFilialBalanca> agregados = pesagemRepository.agregarVolumePorFilialBalanca(
            matriz.getId(), null, null, null);

        assertThat(agregados).hasSize(1);
        assertThat(agregados.get(0).filialNome()).isEqualTo("Matriz Filtro");
    }

    @Test
    void filtraPorBalanca() {
        Filial filial = filialRepository.save(new Filial("Filial Balanca", "Sao Paulo", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja Balanca", 180.0));

        Pesagem pesagemBalancaA = criarPesagem(soja, filial, "BAL1111", "BAL-A", 1000.0, 180.0);
        criarPesagem(soja, filial, "BAL2222", "BAL-B", 300.0, 54.0);

        List<AgregadoVolumePorFilialBalanca> agregados = pesagemRepository.agregarVolumePorFilialBalanca(
            null, pesagemBalancaA.getBalanca().getId(), null, null);

        assertThat(agregados).hasSize(1);
        assertThat(agregados.get(0).balancaCodigo()).isEqualTo("BAL-A");
    }

    @Test
    void filtraPorPeriodoEIgnoraPesagensForaDoIntervalo() {
        Filial filial = filialRepository.save(new Filial("Filial Periodo", "Sao Paulo", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja Periodo", 180.0));
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("PER1111"));
        Balanca balanca = balancaRepository.save(new Balanca("BAL-PER", 500.0, filial));

        Instant dentroDoIntervalo = Instant.parse("2026-06-15T12:00:00Z");
        Instant foraDoIntervalo = Instant.parse("2026-07-01T12:00:00Z");

        TransacaoTransporte transacaoDentro = transacaoTransporteRepository.save(
            new TransacaoTransporte(caminhao, soja, filial));
        pesagemRepository.save(new Pesagem(
            transacaoDentro, balanca, 1500.0, 500.0, 1000.0, dentroDoIntervalo, 180.0));

        Caminhao caminhao2 = caminhaoRepository.save(new Caminhao("PER2222"));
        TransacaoTransporte transacaoFora = transacaoTransporteRepository.save(
            new TransacaoTransporte(caminhao2, soja, filial));
        pesagemRepository.save(new Pesagem(
            transacaoFora, balanca, 800.0, 500.0, 300.0, foraDoIntervalo, 54.0));

        List<AgregadoVolumePorFilialBalanca> agregados = pesagemRepository.agregarVolumePorFilialBalanca(
            null, null, Instant.parse("2026-06-01T00:00:00Z"), Instant.parse("2026-06-30T23:59:59Z"));

        assertThat(agregados).hasSize(1);
        assertThat(agregados.get(0).pesoLiquidoTotal()).isEqualTo(1000.0);
    }

    @Test
    void periodoSemNenhumaPesagemRetornaListaVazia() {
        List<AgregadoVolumePorFilialBalanca> agregados = pesagemRepository.agregarVolumePorFilialBalanca(
            null, null, Instant.parse("2010-01-01T00:00:00Z"), Instant.parse("2010-01-31T23:59:59Z"));

        assertThat(agregados).isEmpty();
    }

    @Test
    void buscaPesagensPorIdsDeTransacaoEIgnoraAsDeOutrasTransacoes() {
        Filial filial = filialRepository.save(new Filial("Filial Rastreabilidade", "Sao Paulo", "SP"));
        TipoGrao soja = tipoGraoRepository.save(new TipoGrao("Soja Rastreabilidade", 180.0));
        Balanca balanca = balancaRepository.save(new Balanca("BAL-RAS", 500.0, filial));

        Pesagem pesagemBuscada = criarPesagem(soja, filial, "RAS1111", balanca, 1000.0, 180.0);
        criarPesagem(soja, filial, "RAS2222", balanca, 500.0, 90.0);

        List<Pesagem> encontradas = pesagemRepository.findByTransacaoTransporte_IdIn(
            List.of(pesagemBuscada.getTransacaoTransporte().getId()));

        assertThat(encontradas).hasSize(1);
        assertThat(encontradas.get(0).getPesoLiquido()).isEqualTo(1000.0);
    }
}
