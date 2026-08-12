package com.serasa.desafio.services;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.exceptions.FilialEmUsoException;
import com.serasa.desafio.exceptions.FilialNaoEncontradaException;
import com.serasa.desafio.repositories.FilialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FilialServiceTest {

    @Mock
    private FilialRepository filialRepository;

    private FilialService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new FilialService(filialRepository);
    }

    @Test
    void criarComDadosValidosSalva() {
        when(filialRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Filial filial = service.criar("Matriz", "Sao Paulo", "SP");

        assertThat(filial.getNome()).isEqualTo("Matriz");
        assertThat(filial.getCidade()).isEqualTo("Sao Paulo");
        assertThat(filial.getUf()).isEqualTo("SP");
    }

    @Test
    void buscarPorIdQuandoNaoExisteLancaExcecao() {
        when(filialRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
            .isInstanceOf(FilialNaoEncontradaException.class);
    }

    @Test
    void atualizarComDadosValidosSalva() {
        Filial existente = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(filialRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(filialRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Filial atualizada = service.atualizar(1L, "Filial Sul", "Porto Alegre", "RS");

        assertThat(atualizada.getNome()).isEqualTo("Filial Sul");
        assertThat(atualizada.getCidade()).isEqualTo("Porto Alegre");
        assertThat(atualizada.getUf()).isEqualTo("RS");
    }

    @Test
    void removerBuscaEDeletaNoRepository() {
        Filial existente = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(filialRepository.findById(1L)).thenReturn(Optional.of(existente));

        service.remover(1L);

        verify(filialRepository).delete(existente);
        verify(filialRepository).flush();
    }

    @Test
    void removerFilialEmUsoLancaExcecao() {
        Filial existente = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(existente, "id", 1L);
        when(filialRepository.findById(1L)).thenReturn(Optional.of(existente));
        doThrow(new DataIntegrityViolationException("FK violation")).when(filialRepository).flush();

        assertThatThrownBy(() -> service.remover(1L))
            .isInstanceOf(FilialEmUsoException.class);
    }

    @Test
    void listarRetornaTodasAsFiliais() {
        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        when(filialRepository.findAll()).thenReturn(java.util.List.of(filial));

        assertThat(service.listar()).containsExactly(filial);
    }
}
