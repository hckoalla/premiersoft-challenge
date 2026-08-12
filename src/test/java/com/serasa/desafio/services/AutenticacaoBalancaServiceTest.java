package com.serasa.desafio.services;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.BalancaDivergenteException;
import com.serasa.desafio.exceptions.TokenInvalidoException;
import com.serasa.desafio.repositories.BalancaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class AutenticacaoBalancaServiceTest {

    @Mock
    private BalancaRepository balancaRepository;

    private AutenticacaoBalancaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new AutenticacaoBalancaService(balancaRepository);
    }

    private Balanca balancaComToken(String codigo, String token) {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca(codigo, 500.0, filial);
        org.springframework.test.util.ReflectionTestUtils.setField(balanca, "token", token);
        return balanca;
    }

    @Test
    void autenticarSemHeaderAuthorizationLancaTokenInvalido() {
        assertThatThrownBy(() -> service.autenticar(null, "BAL-01"))
            .isInstanceOf(TokenInvalidoException.class);
    }

    @Test
    void autenticarComHeaderMalFormatadoLancaTokenInvalido() {
        assertThatThrownBy(() -> service.autenticar("Basic abc123", "BAL-01"))
            .isInstanceOf(TokenInvalidoException.class);
    }

    @Test
    void autenticarComTokenInexistenteLancaTokenInvalido() {
        when(balancaRepository.findByToken("abc-123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.autenticar("Bearer abc-123", "BAL-01"))
            .isInstanceOf(TokenInvalidoException.class);
    }

    @Test
    void autenticarComTokenValidoMasIdDivergenteLancaBalancaDivergente() {
        Balanca balanca = balancaComToken("BAL-01", "abc-123");
        when(balancaRepository.findByToken("abc-123")).thenReturn(Optional.of(balanca));

        assertThatThrownBy(() -> service.autenticar("Bearer abc-123", "BAL-99"))
            .isInstanceOf(BalancaDivergenteException.class);
    }

    @Test
    void autenticarComTokenValidoEIdCorrespondenteNaoLancaExcecao() {
        Balanca balanca = balancaComToken("BAL-01", "abc-123");
        when(balancaRepository.findByToken("abc-123")).thenReturn(Optional.of(balanca));

        assertThatCode(() -> service.autenticar("Bearer abc-123", "BAL-01")).doesNotThrowAnyException();
    }
}
