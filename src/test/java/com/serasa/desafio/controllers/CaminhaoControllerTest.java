package com.serasa.desafio.controllers;

import com.serasa.desafio.services.CaminhaoService;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.exceptions.CaminhaoNaoEncontradoException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CaminhaoController.class)
class CaminhaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CaminhaoService caminhaoService;

    @Test
    void criarComPlacaValidaRetorna201ComLocation() throws Exception {
        Caminhao caminhao = new Caminhao("ABC1D23");
        org.springframework.test.util.ReflectionTestUtils.setField(caminhao, "id", 1L);
        when(caminhaoService.criar("ABC1D23")).thenReturn(caminhao);

        mockMvc.perform(post("/api/caminhoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"placa":"ABC1D23"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/caminhoes/1"))
            .andExpect(jsonPath("$.placa").value("ABC1D23"));
    }

    @Test
    void criarComPlacaEmBrancoRetorna400() throws Exception {
        mockMvc.perform(post("/api/caminhoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"placa":""}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void criarComPlacaDuplicadaRetorna409() throws Exception {
        when(caminhaoService.criar("ABC1D23"))
            .thenThrow(new CodigoDuplicadoException("Já existe um caminhão com a placa 'ABC1D23'"));

        mockMvc.perform(post("/api/caminhoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"placa":"ABC1D23"}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    void listarRetornaListaDeCaminhoes() throws Exception {
        Caminhao caminhao = new Caminhao("ABC1D23");
        when(caminhaoService.listar()).thenReturn(List.of(caminhao));

        mockMvc.perform(get("/api/caminhoes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].placa").value("ABC1D23"));
    }

    @Test
    void buscarPorIdQuandoNaoExisteRetorna404() throws Exception {
        when(caminhaoService.buscarPorId(99L)).thenThrow(new CaminhaoNaoEncontradoException("Caminhão 99 não encontrado"));

        mockMvc.perform(get("/api/caminhoes/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorIdQuandoExisteRetorna200() throws Exception {
        Caminhao caminhao = new Caminhao("ABC1D23");
        org.springframework.test.util.ReflectionTestUtils.setField(caminhao, "id", 1L);
        when(caminhaoService.buscarPorId(1L)).thenReturn(caminhao);

        mockMvc.perform(get("/api/caminhoes/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.placa").value("ABC1D23"));
    }

    @Test
    void atualizarComDadosValidosRetorna200() throws Exception {
        Caminhao caminhao = new Caminhao("XYZ9K88");
        when(caminhaoService.atualizar(1L, "XYZ9K88")).thenReturn(caminhao);

        mockMvc.perform(put("/api/caminhoes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"placa":"XYZ9K88"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.placa").value("XYZ9K88"));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/api/caminhoes/1"))
            .andExpect(status().isNoContent());

        verify(caminhaoService).remover(1L);
    }
}
