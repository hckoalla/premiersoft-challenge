package com.serasa.desafio.controllers;

import com.serasa.desafio.services.TipoGraoService;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.exceptions.TipoGraoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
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

@WebMvcTest(TipoGraoController.class)
class TipoGraoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoGraoService tipoGraoService;

    @Test
    void criarComDadosValidosRetorna201ComLocation() throws Exception {
        TipoGrao tipoGrao = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(tipoGrao, "id", 1L);
        when(tipoGraoService.criar("Soja", 180.50)).thenReturn(tipoGrao);

        mockMvc.perform(post("/api/tipos-grao")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Soja","precoCompraPorTonelada":180.50}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/tipos-grao/1"))
            .andExpect(jsonPath("$.nome").value("Soja"));
    }

    @Test
    void criarComPrecoZeroRetorna400() throws Exception {
        mockMvc.perform(post("/api/tipos-grao")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Soja","precoCompraPorTonelada":0}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void criarComNomeEmBrancoRetorna400() throws Exception {
        mockMvc.perform(post("/api/tipos-grao")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"","precoCompraPorTonelada":180.50}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void listarRetornaListaDeTiposDeGrao() throws Exception {
        TipoGrao tipoGrao = new TipoGrao("Soja", 180.50);
        when(tipoGraoService.listar()).thenReturn(List.of(tipoGrao));

        mockMvc.perform(get("/api/tipos-grao"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Soja"));
    }

    @Test
    void buscarPorIdQuandoNaoExisteRetorna404() throws Exception {
        when(tipoGraoService.buscarPorId(99L)).thenThrow(new TipoGraoNaoEncontradoException("Tipo de grão 99 não encontrado"));

        mockMvc.perform(get("/api/tipos-grao/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorIdQuandoExisteRetorna200() throws Exception {
        TipoGrao tipoGrao = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(tipoGrao, "id", 1L);
        when(tipoGraoService.buscarPorId(1L)).thenReturn(tipoGrao);

        mockMvc.perform(get("/api/tipos-grao/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Soja"));
    }

    @Test
    void atualizarComDadosValidosRetorna200() throws Exception {
        TipoGrao tipoGrao = new TipoGrao("Milho", 95.0);
        when(tipoGraoService.atualizar(1L, "Milho", 95.0)).thenReturn(tipoGrao);

        mockMvc.perform(put("/api/tipos-grao/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Milho","precoCompraPorTonelada":95.0}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Milho"));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/api/tipos-grao/1"))
            .andExpect(status().isNoContent());

        verify(tipoGraoService).remover(1L);
    }
}
