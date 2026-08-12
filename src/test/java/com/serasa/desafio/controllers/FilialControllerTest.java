package com.serasa.desafio.controllers;

import com.serasa.desafio.services.FilialService;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.FilialEmUsoException;
import com.serasa.desafio.exceptions.FilialNaoEncontradaException;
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

@WebMvcTest(FilialController.class)
class FilialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FilialService filialService;

    @Test
    void criarComDadosValidosRetorna201ComLocation() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(filial, "id", 1L);
        when(filialService.criar("Matriz", "Sao Paulo", "SP")).thenReturn(filial);

        mockMvc.perform(post("/api/filiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Matriz","cidade":"Sao Paulo","uf":"SP"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/filiais/1"))
            .andExpect(jsonPath("$.nome").value("Matriz"));
    }

    @Test
    void criarComNomeEmBrancoRetorna400() throws Exception {
        mockMvc.perform(post("/api/filiais")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"","cidade":"Sao Paulo","uf":"SP"}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void listarRetornaListaDeFiliais() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        when(filialService.listar()).thenReturn(List.of(filial));

        mockMvc.perform(get("/api/filiais"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Matriz"));
    }

    @Test
    void buscarPorIdQuandoNaoExisteRetorna404() throws Exception {
        when(filialService.buscarPorId(99L)).thenThrow(new FilialNaoEncontradaException("Filial 99 não encontrada"));

        mockMvc.perform(get("/api/filiais/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorIdQuandoExisteRetorna200() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(filial, "id", 1L);
        when(filialService.buscarPorId(1L)).thenReturn(filial);

        mockMvc.perform(get("/api/filiais/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Matriz"));
    }

    @Test
    void atualizarComDadosValidosRetorna200() throws Exception {
        Filial filial = new Filial("Filial Sul", "Porto Alegre", "RS");
        when(filialService.atualizar(1L, "Filial Sul", "Porto Alegre", "RS")).thenReturn(filial);

        mockMvc.perform(put("/api/filiais/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Filial Sul","cidade":"Porto Alegre","uf":"RS"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cidade").value("Porto Alegre"));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/api/filiais/1"))
            .andExpect(status().isNoContent());

        verify(filialService).remover(1L);
    }

    @Test
    void removerFilialEmUsoRetorna409() throws Exception {
        org.mockito.Mockito.doThrow(new FilialEmUsoException("Filial 1 está em uso e não pode ser removida"))
            .when(filialService).remover(1L);

        mockMvc.perform(delete("/api/filiais/1"))
            .andExpect(status().isConflict());
    }
}
