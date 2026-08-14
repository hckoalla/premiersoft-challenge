package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.PesagemRastreabilidadeDto;
import com.serasa.desafio.services.dto.RelatorioRastreabilidadeCaminhaoDto;
import com.serasa.desafio.services.RelatorioRastreabilidadeCaminhaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RelatorioRastreabilidadeCaminhaoController.class)
class RelatorioRastreabilidadeCaminhaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RelatorioRastreabilidadeCaminhaoService relatorioRastreabilidadeCaminhaoService;

    @Test
    void listarRetornaOHistoricoDoCaminhao() throws Exception {
        when(relatorioRastreabilidadeCaminhaoService.gerar("ABC1D23")).thenReturn(List.of(
            new RelatorioRastreabilidadeCaminhaoDto(
                "Soja", "Matriz", Instant.parse("2026-01-01T10:00:00Z"), Instant.parse("2026-01-01T11:00:00Z"),
                new PesagemRastreabilidadeDto(1500.0, 500.0, 1000.0, 180.0))));

        mockMvc.perform(get("/api/relatorios/rastreabilidade-caminhao").param("placa", "ABC1D23"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].tipoGraoNome").value("Soja"))
            .andExpect(jsonPath("$[0].filialOrigemNome").value("Matriz"))
            .andExpect(jsonPath("$[0].pesagem.pesoLiquido").value(1000.0));
    }

    @Test
    void caminhaoSemHistoricoRetornaListaVazia() throws Exception {
        when(relatorioRastreabilidadeCaminhaoService.gerar("ZZZ0000")).thenReturn(List.of());

        mockMvc.perform(get("/api/relatorios/rastreabilidade-caminhao").param("placa", "ZZZ0000"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
    }
}
