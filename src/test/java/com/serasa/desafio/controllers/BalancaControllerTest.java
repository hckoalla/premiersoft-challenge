package com.serasa.desafio.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.serasa.desafio.services.BalancaService;
import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.BalancaNaoEncontradaException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BalancaController.class)
class BalancaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BalancaService balancaService;

    @Test
    void criarComDadosValidosRetorna201ComLocation() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca("BAL-01", 500.0, filial);
        org.springframework.test.util.ReflectionTestUtils.setField(balanca, "id", 1L);
        when(balancaService.criar("BAL-01", 500.0, 1L)).thenReturn(balanca);

        mockMvc.perform(post("/api/balancas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"BAL-01","tara":500.0,"filialId":1}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/balancas/1"))
            .andExpect(jsonPath("$.codigo").value("BAL-01"))
            .andExpect(jsonPath("$.token").value(balanca.getToken()));
    }

    @Test
    void criarComCodigoDuplicadoRetorna409() throws Exception {
        when(balancaService.criar(eq("BAL-01"), eq(500.0), eq(1L)))
            .thenThrow(new CodigoDuplicadoException("Já existe uma balança com o código 'BAL-01'"));

        mockMvc.perform(post("/api/balancas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"BAL-01","tara":500.0,"filialId":1}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    void criarComFilialInexistenteRetorna400() throws Exception {
        when(balancaService.criar(eq("BAL-01"), eq(500.0), eq(99L)))
            .thenThrow(new ReferenciaInvalidaException("Filial 99 não encontrada"));

        mockMvc.perform(post("/api/balancas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"BAL-01","tara":500.0,"filialId":99}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void criarComTaraNegativaRetorna400() throws Exception {
        mockMvc.perform(post("/api/balancas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"BAL-01","tara":-1,"filialId":1}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void criarComCodigoEmBrancoRetorna400() throws Exception {
        mockMvc.perform(post("/api/balancas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"","tara":500.0,"filialId":1}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void buscarPorIdQuandoNaoExisteRetorna404() throws Exception {
        when(balancaService.buscarPorId(99L)).thenThrow(new BalancaNaoEncontradaException("Balança 99 não encontrada"));

        mockMvc.perform(get("/api/balancas/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorIdQuandoExisteRetorna200() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca("BAL-01", 500.0, filial);
        org.springframework.test.util.ReflectionTestUtils.setField(balanca, "id", 1L);
        when(balancaService.buscarPorId(1L)).thenReturn(balanca);

        mockMvc.perform(get("/api/balancas/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigo").value("BAL-01"));
    }

    @Test
    void listarRetornaListaDeBalancas() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca("BAL-01", 500.0, filial);
        when(balancaService.listar()).thenReturn(List.of(balanca));

        mockMvc.perform(get("/api/balancas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].codigo").value("BAL-01"));
    }

    @Test
    void atualizarComDadosValidosRetorna200() throws Exception {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca("BAL-01", 600.0, filial);
        org.springframework.test.util.ReflectionTestUtils.setField(balanca, "id", 1L);
        when(balancaService.atualizar(1L, "BAL-01", 600.0, 1L)).thenReturn(balanca);

        mockMvc.perform(put("/api/balancas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"codigo":"BAL-01","tara":600.0,"filialId":1}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tara").value(600.0));
    }

    @Test
    void removerRetorna204() throws Exception {
        mockMvc.perform(delete("/api/balancas/1"))
            .andExpect(status().isNoContent());

        verify(balancaService).remover(1L);
    }
}
