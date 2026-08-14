package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.RelatorioVolumeDto;
import com.serasa.desafio.services.RelatorioVolumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RelatorioVolumeController.class)
class RelatorioVolumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RelatorioVolumeService relatorioVolumeService;

    @Test
    void listarSemFiltrosRetornaORelatorioCompleto() throws Exception {
        when(relatorioVolumeService.gerar(isNull(), isNull(), isNull(), isNull())).thenReturn(List.of(
            new RelatorioVolumeDto("Matriz", "BAL-01", 1500.0, 3L)));

        mockMvc.perform(get("/api/relatorios/volume"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].filialNome").value("Matriz"))
            .andExpect(jsonPath("$[0].balancaCodigo").value("BAL-01"))
            .andExpect(jsonPath("$[0].pesoLiquidoTotal").value(1500.0))
            .andExpect(jsonPath("$[0].quantidadePesagens").value(3));
    }

    @Test
    void listarComFiltrosRepassaOsParametrosParaOService() throws Exception {
        when(relatorioVolumeService.gerar(eq(1L), eq(2L), any(Instant.class), any(Instant.class)))
            .thenReturn(List.of());

        mockMvc.perform(get("/api/relatorios/volume")
                .param("filialId", "1")
                .param("balancaId", "2")
                .param("dataInicio", "2026-01-01T00:00:00Z")
                .param("dataFim", "2026-01-31T23:59:59Z"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void periodoSemPesagemRetornaListaVazia() throws Exception {
        when(relatorioVolumeService.gerar(isNull(), isNull(), any(Instant.class), any(Instant.class)))
            .thenReturn(List.of());

        mockMvc.perform(get("/api/relatorios/volume")
                .param("dataInicio", "2026-06-01T00:00:00Z")
                .param("dataFim", "2026-06-30T23:59:59Z"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
    }
}
