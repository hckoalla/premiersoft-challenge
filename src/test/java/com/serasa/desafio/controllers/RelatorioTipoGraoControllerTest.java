package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.RelatorioTipoGraoDto;
import com.serasa.desafio.services.RelatorioTipoGraoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RelatorioTipoGraoController.class)
class RelatorioTipoGraoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RelatorioTipoGraoService relatorioTipoGraoService;

    @Test
    void listarRetornaORelatorioCompleto() throws Exception {
        when(relatorioTipoGraoService.gerar()).thenReturn(List.of(
            new RelatorioTipoGraoDto("Soja", 180.0, 32000.0, 0.10, 198.0, 5760.0)));

        mockMvc.perform(get("/api/relatorios/tipos-grao"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Soja"))
            .andExpect(jsonPath("$[0].quantidadeDisponivel").value(32000.0))
            .andExpect(jsonPath("$[0].margemAplicada").value(0.10))
            .andExpect(jsonPath("$[0].precoVendaSugerido").value(198.0))
            .andExpect(jsonPath("$[0].custoTotalComprado").value(5760.0));
    }

    @Test
    void listarSemTiposDeGraoRetornaListaVazia() throws Exception {
        when(relatorioTipoGraoService.gerar()).thenReturn(List.of());

        mockMvc.perform(get("/api/relatorios/tipos-grao"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
    }
}
