package com.serasa.desafio.controllers;

import com.serasa.desafio.services.EstabilizacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PesagemController.class)
class PesagemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EstabilizacaoService estabilizacaoService;

    @Test
    void recebeLeituraNoFormatoDoEsp32ERespondeAccepted() throws Exception {
        String payload = """
            {"id":"BAL-01","plate":"ABC1D23","weight":32000.5}
            """;

        mockMvc.perform(post("/api/balancas/leituras")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isAccepted());

        verify(estabilizacaoService).processarLeitura(eq("BAL-01"), eq("ABC1D23"), eq(32000.5));
    }

    @Test
    void payloadSemCamposObrigatoriosAindaAssimEhAceito() throws Exception {
        // contrato do ESP32 nao declara campos obrigatorios no protocolo (fire-and-forget) —
        // o controller nao deve rejeitar, so repassa o que recebeu pro service
        String payload = """
            {"id":"BAL-02","plate":"XYZ9K88","weight":0}
            """;

        mockMvc.perform(post("/api/balancas/leituras")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isAccepted());

        verify(estabilizacaoService).processarLeitura(eq("BAL-02"), eq("XYZ9K88"), eq(0.0));
    }

    @Test
    void requisicaoComJsonInvalidoNaoChamaOService() throws Exception {
        mockMvc.perform(post("/api/balancas/leituras")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ isso nao eh json valido"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(estabilizacaoService);
    }
}
