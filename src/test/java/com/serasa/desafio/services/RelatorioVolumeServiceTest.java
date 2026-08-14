package com.serasa.desafio.services;

import com.serasa.desafio.repositories.AgregadoVolumePorFilialBalanca;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.services.dto.RelatorioVolumeDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RelatorioVolumeServiceTest {

    @Mock
    private PesagemRepository pesagemRepository;

    private RelatorioVolumeService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new RelatorioVolumeService(pesagemRepository);
    }

    @Test
    void repassaOsFiltrosParaARepositoryEMapeiaOResultado() {
        Instant dataInicio = Instant.parse("2026-01-01T00:00:00Z");
        Instant dataFim = Instant.parse("2026-01-31T23:59:59Z");
        when(pesagemRepository.agregarVolumePorFilialBalanca(1L, 2L, dataInicio, dataFim)).thenReturn(
            List.of(new AgregadoVolumePorFilialBalanca(1L, "Matriz", 2L, "BAL-01", 1500.0, 3L)));

        List<RelatorioVolumeDto> relatorio = service.gerar(1L, 2L, dataInicio, dataFim);

        assertThat(relatorio).hasSize(1);
        RelatorioVolumeDto item = relatorio.get(0);
        assertThat(item.filialNome()).isEqualTo("Matriz");
        assertThat(item.balancaCodigo()).isEqualTo("BAL-01");
        assertThat(item.pesoLiquidoTotal()).isEqualTo(1500.0);
        assertThat(item.quantidadePesagens()).isEqualTo(3L);
    }

    @Test
    void semFiltrosRepassaTodosOsParametrosComoNuloERetornaListaVazia() {
        when(pesagemRepository.agregarVolumePorFilialBalanca(null, null, null, null)).thenReturn(List.of());

        List<RelatorioVolumeDto> relatorio = service.gerar(null, null, null, null);

        assertThat(relatorio).isEmpty();
        verify(pesagemRepository).agregarVolumePorFilialBalanca(null, null, null, null);
    }
}
