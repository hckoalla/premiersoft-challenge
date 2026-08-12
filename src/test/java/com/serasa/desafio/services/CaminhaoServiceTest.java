package com.serasa.desafio.services;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.exceptions.CaminhaoNaoEncontradoException;
import com.serasa.desafio.exceptions.CodigoDuplicadoException;
import com.serasa.desafio.repositories.CaminhaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CaminhaoServiceTest {

    @Mock
    private CaminhaoRepository caminhaoRepository;

    private CaminhaoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CaminhaoService(caminhaoRepository);
    }

    @Test
    void criarComPlacaJaExistenteLancaExcecao() {
        when(caminhaoRepository.existsByPlaca("ABC1D23")).thenReturn(true);

        assertThatThrownBy(() -> service.criar("ABC1D23"))
            .isInstanceOf(CodigoDuplicadoException.class);

        verify(caminhaoRepository, never()).save(any());
    }

    @Test
    void criarComPlacaValidaSalva() {
        when(caminhaoRepository.existsByPlaca("ABC1D23")).thenReturn(false);
        when(caminhaoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Caminhao caminhao = service.criar("ABC1D23");

        assertThat(caminhao.getPlaca()).isEqualTo("ABC1D23");
    }

    @Test
    void buscarPorIdQuandoNaoExisteLancaExcecao() {
        when(caminhaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
            .isInstanceOf(CaminhaoNaoEncontradoException.class);
    }

    @Test
    void atualizarComPlacaDeOutroCaminhaoLancaExcecao() {
        Caminhao existente = new Caminhao("ABC1D23");
        Caminhao outro = new Caminhao("XYZ9K88");
        ReflectionTestUtils.setField(existente, "id", 1L);
        ReflectionTestUtils.setField(outro, "id", 2L);
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(caminhaoRepository.findByPlaca("XYZ9K88")).thenReturn(Optional.of(outro));

        assertThatThrownBy(() -> service.atualizar(1L, "XYZ9K88"))
            .isInstanceOf(CodigoDuplicadoException.class);
    }

    @Test
    void atualizarMantendoAMesmaPlacaNaoLancaExcecao() {
        Caminhao existente = new Caminhao("ABC1D23");
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(caminhaoRepository.findByPlaca("ABC1D23")).thenReturn(Optional.of(existente));
        when(caminhaoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Caminhao atualizado = service.atualizar(1L, "ABC1D23");

        assertThat(atualizado.getPlaca()).isEqualTo("ABC1D23");
    }

    @Test
    void removerBuscaEDeletaNoRepository() {
        Caminhao existente = new Caminhao("ABC1D23");
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.remover(1L);

        verify(caminhaoRepository).delete(existente);
    }

    @Test
    void listarRetornaTodosOsCaminhoes() {
        Caminhao caminhao = new Caminhao("ABC1D23");
        when(caminhaoRepository.findAll()).thenReturn(List.of(caminhao));

        assertThat(service.listar()).containsExactly(caminhao);
    }
}
