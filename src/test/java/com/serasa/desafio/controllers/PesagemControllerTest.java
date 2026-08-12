package com.serasa.desafio.controllers;

import com.serasa.desafio.exceptions.BalancaDivergenteException;
import com.serasa.desafio.exceptions.TokenInvalidoException;
import com.serasa.desafio.services.AutenticacaoBalancaService;
import com.serasa.desafio.services.EstabilizacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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

    @MockBean
    private AutenticacaoBalancaService autenticacaoBalancaService;

    @Test
    void recebeLeituraNoFormatoDoEsp32ERespondeAccepted() throws Exception {
        String payload = """
            {"id":"BAL-01","plate":"ABC1D23","weight":32000.5}
            """;

        mockMvc.perform(post("/api/balancas/leituras")
                .header("Authorization", "Bearer abc-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isAccepted());

        verify(autenticacaoBalancaService).autenticar("Bearer abc-123", "BAL-01");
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
                .header("Authorization", "Bearer abc-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isAccepted());

        verify(estabilizacaoService).processarLeitura(eq("BAL-02"), eq("XYZ9K88"), eq(0.0));
    }

    @Test
    void requisicaoComJsonInvalidoNaoChamaOService() throws Exception {
        mockMvc.perform(post("/api/balancas/leituras")
                .header("Authorization", "Bearer abc-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ isso nao eh json valido"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(estabilizacaoService);
    }

    @Test
    void requisicaoSemHeaderAuthorizationRetorna401ENaoProcessaLeitura() throws Exception {
        doThrow(new TokenInvalidoException("Header Authorization ausente ou mal formatado"))
            .when(autenticacaoBalancaService).autenticar(null, "BAL-01");

        mockMvc.perform(post("/api/balancas/leituras")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":"BAL-01","plate":"ABC1D23","weight":32000.5}
                    """))
            .andExpect(status().isUnauthorized());

        verifyNoInteractions(estabilizacaoService);
    }

    @Test
    void requisicaoComTokenInvalidoRetorna401ENaoProcessaLeitura() throws Exception {
        doThrow(new TokenInvalidoException("Token de autenticação inválido"))
            .when(autenticacaoBalancaService).autenticar("Bearer token-invalido", "BAL-01");

        mockMvc.perform(post("/api/balancas/leituras")
                .header("Authorization", "Bearer token-invalido")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":"BAL-01","plate":"ABC1D23","weight":32000.5}
                    """))
            .andExpect(status().isUnauthorized());

        verifyNoInteractions(estabilizacaoService);
    }

    @Test
    void requisicaoComBalancaDivergenteRetorna403ENaoProcessaLeitura() throws Exception {
        doThrow(new BalancaDivergenteException("Token não corresponde à balança 'BAL-01' informada na leitura"))
            .when(autenticacaoBalancaService).autenticar("Bearer token-de-outra-balanca", "BAL-01");

        mockMvc.perform(post("/api/balancas/leituras")
                .header("Authorization", "Bearer token-de-outra-balanca")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"id":"BAL-01","plate":"ABC1D23","weight":32000.5}
                    """))
            .andExpect(status().isForbidden());

        verifyNoInteractions(estabilizacaoService);
    }
}
