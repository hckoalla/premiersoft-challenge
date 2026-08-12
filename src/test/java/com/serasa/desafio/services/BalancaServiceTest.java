package com.serasa.desafio.services;

import com.serasa.desafio.services.BalancaService;
import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.BalancaNaoEncontradaException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import com.serasa.desafio.repositories.BalancaRepository;
import com.serasa.desafio.repositories.FilialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BalancaServiceTest {

    @Mock
    private BalancaRepository balancaRepository;

    @Mock
    private FilialRepository filialRepository;

    private BalancaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new BalancaService(balancaRepository, filialRepository);
    }

    @Test
    void criarComCodigoJaExistenteLancaExcecao() {
        when(balancaRepository.existsByCodigo("BAL-01")).thenReturn(true);

        assertThatThrownBy(() -> service.criar("BAL-01", 500.0, 1L))
            .isInstanceOf(CodigoDuplicadoException.class);

        verify(filialRepository, never()).findById(anyLong());
        verify(balancaRepository, never()).save(any());
    }

    @Test
    void criarComFilialInexistenteLancaExcecao() {
        when(balancaRepository.existsByCodigo("BAL-01")).thenReturn(false);
        when(filialRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar("BAL-01", 500.0, 1L))
            .isInstanceOf(ReferenciaInvalidaException.class);

        verify(balancaRepository, never()).save(any());
    }

    @Test
    void criarComDadosValidosGeraTokenESalva() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        when(balancaRepository.existsByCodigo("BAL-01")).thenReturn(false);
        when(filialRepository.findById(1L)).thenReturn(Optional.of(filial));
        when(balancaRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Balanca balanca = service.criar("BAL-01", 500.0, 1L);

        assertThat(balanca.getCodigo()).isEqualTo("BAL-01");
        assertThat(balanca.getTara()).isEqualTo(500.0);
        assertThat(balanca.getFilial()).isSameAs(filial);
        assertThat(balanca.getToken()).isNotBlank();
    }

    @Test
    void listarRetornaTodasAsBalancasDoRepository() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca balanca = new Balanca("BAL-01", 500.0, filial);
        when(balancaRepository.findAll()).thenReturn(java.util.List.of(balanca));

        assertThat(service.listar()).containsExactly(balanca);
    }

    @Test
    void buscarPorIdQuandoNaoExisteLancaExcecao() {
        when(balancaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
            .isInstanceOf(BalancaNaoEncontradaException.class);
    }

    @Test
    void atualizarComCodigoDeOutraBalancaLancaExcecao() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca existente = new Balanca("BAL-01", 500.0, filial);
        Balanca outra = new Balanca("BAL-02", 300.0, filial);
        ReflectionTestUtils.setField(existente, "id", 1L);
        ReflectionTestUtils.setField(outra, "id", 2L);
        when(balancaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(balancaRepository.findByCodigo("BAL-02")).thenReturn(Optional.of(outra));

        assertThatThrownBy(() -> service.atualizar(1L, "BAL-02", 500.0, 1L))
            .isInstanceOf(CodigoDuplicadoException.class);
    }

    @Test
    void atualizarMantendoOMesmoCodigoNaoLancaExcecao() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca existente = new Balanca("BAL-01", 500.0, filial);
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(balancaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(balancaRepository.findByCodigo("BAL-01")).thenReturn(Optional.of(existente));
        when(filialRepository.findById(1L)).thenReturn(Optional.of(filial));
        when(balancaRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Balanca atualizada = service.atualizar(1L, "BAL-01", 600.0, 1L);

        assertThat(atualizada.getTara()).isEqualTo(600.0);
    }

    @Test
    void removerBuscaEDeletaNoRepository() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Balanca existente = new Balanca("BAL-01", 500.0, filial);
        when(balancaRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.remover(1L);

        verify(balancaRepository).delete(existente);
    }
}
