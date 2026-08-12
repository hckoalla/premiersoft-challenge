package com.serasa.desafio.pesagem;

import com.serasa.desafio.cadastros.Balanca;
import com.serasa.desafio.cadastros.BalancaRepository;
import com.serasa.desafio.cadastros.Caminhao;
import com.serasa.desafio.cadastros.CaminhaoRepository;
import com.serasa.desafio.cadastros.Filial;
import com.serasa.desafio.cadastros.FilialRepository;
import com.serasa.desafio.cadastros.TipoGrao;
import com.serasa.desafio.cadastros.TipoGraoRepository;
import com.serasa.desafio.cadastros.TransacaoTransporte;
import com.serasa.desafio.cadastros.TransacaoTransporteRepository;
import com.serasa.desafio.core.dto.PesagemEstabilizadaDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

// Roda contra o MariaDB real do docker-compose, nao Testcontainers (ver backlog/README.md#gotchas-conhecidos) — requer `docker compose up -d` rodando antes de `mvn verify`.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PersistenciaPesagemService.class)
class PersistenciaPesagemServiceIT {

    @Autowired
    private PersistenciaPesagemService persistenciaPesagemService;

    @Autowired
    private PesagemRepository pesagemRepository;

    @Autowired
    private BalancaRepository balancaRepository;

    @Autowired
    private CaminhaoRepository caminhaoRepository;

    @Autowired
    private TipoGraoRepository tipoGraoRepository;

    @Autowired
    private FilialRepository filialRepository;

    @Autowired
    private TransacaoTransporteRepository transacaoRepository;

    @Test
    void aoEstabilizarPersisteAPesagemEFechaATransacao() {
        Filial filial = filialRepository.save(new Filial("Matriz", "Sao Paulo", "SP"));
        Caminhao caminhao = caminhaoRepository.save(new Caminhao("ABC1D23"));
        TipoGrao tipoGrao = tipoGraoRepository.save(new TipoGrao("Soja", 180.0));
        Balanca balanca = balancaRepository.save(new Balanca("BAL-01", 500.0, filial));
        TransacaoTransporte transacao = transacaoRepository.save(new TransacaoTransporte(caminhao, tipoGrao, filial));

        persistenciaPesagemService.aoEstabilizar(new PesagemEstabilizadaDto("BAL-01", "ABC1D23", 32500.0, Instant.now()));

        assertThat(pesagemRepository.findAll()).hasSize(1);
        Pesagem pesagem = pesagemRepository.findAll().get(0);
        assertThat(pesagem.getPesoLiquido()).isEqualTo(32000.0);
        assertThat(pesagem.getCustoDaCarga()).isCloseTo(5760.0, within(0.001));
        assertThat(pesagem.getBalanca().getCodigo()).isEqualTo("BAL-01");

        TransacaoTransporte transacaoAtualizada = transacaoRepository.findById(transacao.getId()).orElseThrow();
        assertThat(transacaoAtualizada.isFechada()).isTrue();
    }

    @Test
    void aoEstabilizarComBalancaDesconhecidaNaoPersisteNadaNoBanco() {
        persistenciaPesagemService.aoEstabilizar(new PesagemEstabilizadaDto("BAL-DESCONHECIDA", "ABC1D23", 32500.0, Instant.now()));

        assertThat(pesagemRepository.findAll()).isEmpty();
    }
}
