package com.serasa.desafio.services;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.exceptions.TipoGraoNaoEncontradoException;
import com.serasa.desafio.repositories.TipoGraoRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TipoGraoServiceTest {

    @Mock
    private TipoGraoRepository tipoGraoRepository;

    private TipoGraoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TipoGraoService(tipoGraoRepository);
    }

    @Test
    void criarComDadosValidosSalva() {
        when(tipoGraoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        TipoGrao tipoGrao = service.criar("Soja", 180.50);

        assertThat(tipoGrao.getNome()).isEqualTo("Soja");
        assertThat(tipoGrao.getPrecoCompraPorTonelada()).isEqualTo(180.50);
    }

    @Test
    void buscarPorIdQuandoNaoExisteLancaExcecao() {
        when(tipoGraoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
            .isInstanceOf(TipoGraoNaoEncontradoException.class);
    }

    @Test
    void atualizarComDadosValidosSalva() {
        TipoGrao existente = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(tipoGraoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tipoGraoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        TipoGrao atualizado = service.atualizar(1L, "Milho", 95.0);

        assertThat(atualizado.getNome()).isEqualTo("Milho");
        assertThat(atualizado.getPrecoCompraPorTonelada()).isEqualTo(95.0);
    }

    @Test
    void removerBuscaEDeletaNoRepository() {
        TipoGrao existente = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(tipoGraoRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.remover(1L);

        verify(tipoGraoRepository).delete(existente);
    }

    @Test
    void listarRetornaTodosOsTiposDeGrao() {
        TipoGrao tipoGrao = new TipoGrao("Soja", 180.50);
        when(tipoGraoRepository.findAll()).thenReturn(List.of(tipoGrao));

        assertThat(service.listar()).containsExactly(tipoGrao);
    }
}
