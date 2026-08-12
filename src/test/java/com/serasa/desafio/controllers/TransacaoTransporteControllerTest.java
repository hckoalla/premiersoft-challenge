package com.serasa.desafio.controllers;

import com.serasa.desafio.services.TransacaoTransporteService;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import com.serasa.desafio.exceptions.TransacaoFechadaException;
import com.serasa.desafio.exceptions.TransacaoJaAbertaException;
import com.serasa.desafio.exceptions.TransacaoTransporteNaoEncontradaException;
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

@WebMvcTest(TransacaoTransporteController.class)
class TransacaoTransporteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransacaoTransporteService transacaoService;

    private Caminhao caminhao;
    private TipoGrao tipoGrao;
    private Filial filial;

    private TransacaoTransporte novaTransacao() {
        caminhao = new Caminhao("ABC1D23");
        ReflectionTestUtils.setField(caminhao, "id", 1L);
        tipoGrao = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(tipoGrao, "id", 2L);
        filial = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(filial, "id", 3L);
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        ReflectionTestUtils.setField(transacao, "id", 10L);
        return transacao;
    }

    @Test
    void criarComDadosValidosRetorna201ComLocation() throws Exception {
        TransacaoTransporte transacao = novaTransacao();
        when(transacaoService.criar(1L, 2L, 3L)).thenReturn(transacao);

        mockMvc.perform(post("/api/transacoes-transporte")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"caminhaoId":1,"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/transacoes-transporte/10"))
            .andExpect(jsonPath("$.caminhaoId").value(1))
            .andExpect(jsonPath("$.dataHoraFim").doesNotExist());
    }

    @Test
    void criarComCaminhaoJaAbertoRetorna409() throws Exception {
        when(transacaoService.criar(1L, 2L, 3L))
            .thenThrow(new TransacaoJaAbertaException("Caminhão ABC1D23 já tem uma transação de transporte em aberto"));

        mockMvc.perform(post("/api/transacoes-transporte")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"caminhaoId":1,"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    void criarComReferenciaInvalidaRetorna400() throws Exception {
        when(transacaoService.criar(99L, 2L, 3L))
            .thenThrow(new ReferenciaInvalidaException("Caminhão 99 não encontrado"));

        mockMvc.perform(post("/api/transacoes-transporte")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"caminhaoId":99,"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void criarSemCaminhaoIdRetorna400() throws Exception {
        mockMvc.perform(post("/api/transacoes-transporte")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void listarComFiltroAbertaRetornaLista() throws Exception {
        TransacaoTransporte transacao = novaTransacao();
        when(transacaoService.listar(true)).thenReturn(List.of(transacao));

        mockMvc.perform(get("/api/transacoes-transporte?aberta=true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].caminhaoId").value(1));
    }

    @Test
    void buscarPorIdQuandoNaoExisteRetorna404() throws Exception {
        when(transacaoService.buscarPorId(99L))
            .thenThrow(new TransacaoTransporteNaoEncontradaException("Transação de transporte 99 não encontrada"));

        mockMvc.perform(get("/api/transacoes-transporte/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorIdQuandoExisteRetorna200() throws Exception {
        TransacaoTransporte transacao = novaTransacao();
        when(transacaoService.buscarPorId(10L)).thenReturn(transacao);

        mockMvc.perform(get("/api/transacoes-transporte/10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.caminhaoId").value(1));
    }

    @Test
    void atualizarComDadosValidosRetorna200() throws Exception {
        TransacaoTransporte transacao = novaTransacao();
        when(transacaoService.atualizar(10L, 1L, 2L, 3L)).thenReturn(transacao);

        mockMvc.perform(put("/api/transacoes-transporte/10")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"caminhaoId":1,"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.caminhaoId").value(1));
    }

    @Test
    void atualizarQuandoFechadaRetorna409() throws Exception {
        when(transacaoService.atualizar(10L, 1L, 2L, 3L))
            .thenThrow(new TransacaoFechadaException("Transação 10 já está fechada e não pode ser editada"));

        mockMvc.perform(put("/api/transacoes-transporte/10")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"caminhaoId":1,"tipoGraoId":2,"filialId":3}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    void removerQuandoAbertaRetorna204() throws Exception {
        mockMvc.perform(delete("/api/transacoes-transporte/10"))
            .andExpect(status().isNoContent());

        verify(transacaoService).remover(10L);
    }

    @Test
    void removerQuandoFechadaRetorna409() throws Exception {
        org.mockito.Mockito.doThrow(new TransacaoFechadaException("Transação 10 já está fechada e não pode ser removida"))
            .when(transacaoService).remover(10L);

        mockMvc.perform(delete("/api/transacoes-transporte/10"))
            .andExpect(status().isConflict());
    }
}
