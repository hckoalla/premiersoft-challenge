package com.serasa.desafio.services;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.exceptions.ReferenciaInvalidaException;
import com.serasa.desafio.exceptions.TransacaoFechadaException;
import com.serasa.desafio.exceptions.TransacaoJaAbertaException;
import com.serasa.desafio.exceptions.TransacaoTransporteNaoEncontradaException;
import com.serasa.desafio.repositories.CaminhaoRepository;
import com.serasa.desafio.repositories.FilialRepository;
import com.serasa.desafio.repositories.TipoGraoRepository;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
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

class TransacaoTransporteServiceTest {

    @Mock
    private TransacaoTransporteRepository transacaoRepository;

    @Mock
    private CaminhaoRepository caminhaoRepository;

    @Mock
    private TipoGraoRepository tipoGraoRepository;

    @Mock
    private FilialRepository filialRepository;

    private TransacaoTransporteService service;

    private Caminhao caminhao;
    private TipoGrao tipoGrao;
    private Filial filial;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TransacaoTransporteService(transacaoRepository, caminhaoRepository, tipoGraoRepository, filialRepository);

        caminhao = new Caminhao("ABC1D23");
        ReflectionTestUtils.setField(caminhao, "id", 1L);
        tipoGrao = new TipoGrao("Soja", 180.50);
        ReflectionTestUtils.setField(tipoGrao, "id", 2L);
        filial = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(filial, "id", 3L);
    }

    @Test
    void criarComDadosValidosDefineInicioESalva() {
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(caminhao));
        when(tipoGraoRepository.findById(2L)).thenReturn(Optional.of(tipoGrao));
        when(filialRepository.findById(3L)).thenReturn(Optional.of(filial));
        when(transacaoRepository.existsByCaminhaoAndDataHoraFimIsNull(caminhao)).thenReturn(false);
        when(transacaoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        TransacaoTransporte transacao = service.criar(1L, 2L, 3L);

        assertThat(transacao.getCaminhao()).isSameAs(caminhao);
        assertThat(transacao.getTipoGrao()).isSameAs(tipoGrao);
        assertThat(transacao.getFilial()).isSameAs(filial);
        assertThat(transacao.getDataHoraInicio()).isNotNull();
        assertThat(transacao.getDataHoraFim()).isNull();
        assertThat(transacao.isFechada()).isFalse();
    }

    @Test
    void criarQuandoCaminhaoJaTemTransacaoAbertaLancaExcecao() {
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(caminhao));
        when(tipoGraoRepository.findById(2L)).thenReturn(Optional.of(tipoGrao));
        when(filialRepository.findById(3L)).thenReturn(Optional.of(filial));
        when(transacaoRepository.existsByCaminhaoAndDataHoraFimIsNull(caminhao)).thenReturn(true);

        assertThatThrownBy(() -> service.criar(1L, 2L, 3L))
            .isInstanceOf(TransacaoJaAbertaException.class);

        verify(transacaoRepository, never()).save(any());
    }

    @Test
    void criarComCaminhaoInexistenteLancaExcecao() {
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(1L, 2L, 3L))
            .isInstanceOf(ReferenciaInvalidaException.class);
    }

    @Test
    void criarComTipoGraoInexistenteLancaExcecao() {
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(caminhao));
        when(tipoGraoRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(1L, 2L, 3L))
            .isInstanceOf(ReferenciaInvalidaException.class);
    }

    @Test
    void criarComFilialInexistenteLancaExcecao() {
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(caminhao));
        when(tipoGraoRepository.findById(2L)).thenReturn(Optional.of(tipoGrao));
        when(filialRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(1L, 2L, 3L))
            .isInstanceOf(ReferenciaInvalidaException.class);
    }

    @Test
    void buscarPorIdQuandoNaoExisteLancaExcecao() {
        when(transacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
            .isInstanceOf(TransacaoTransporteNaoEncontradaException.class);
    }

    @Test
    void atualizarQuandoAbertaSalva() {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        when(transacaoRepository.findById(10L)).thenReturn(Optional.of(transacao));
        when(caminhaoRepository.findById(1L)).thenReturn(Optional.of(caminhao));
        when(tipoGraoRepository.findById(2L)).thenReturn(Optional.of(tipoGrao));
        when(filialRepository.findById(3L)).thenReturn(Optional.of(filial));
        when(transacaoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        TransacaoTransporte atualizada = service.atualizar(10L, 1L, 2L, 3L);

        assertThat(atualizada.getCaminhao()).isSameAs(caminhao);
    }

    @Test
    void atualizarQuandoFechadaLancaExcecao() {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        transacao.fechar();
        when(transacaoRepository.findById(10L)).thenReturn(Optional.of(transacao));

        assertThatThrownBy(() -> service.atualizar(10L, 1L, 2L, 3L))
            .isInstanceOf(TransacaoFechadaException.class);
    }

    @Test
    void removerQuandoAbertaDeleta() {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        when(transacaoRepository.findById(10L)).thenReturn(Optional.of(transacao));

        service.remover(10L);

        verify(transacaoRepository).delete(transacao);
    }

    @Test
    void removerQuandoFechadaLancaExcecao() {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        transacao.fechar();
        when(transacaoRepository.findById(10L)).thenReturn(Optional.of(transacao));

        assertThatThrownBy(() -> service.remover(10L))
            .isInstanceOf(TransacaoFechadaException.class);

        verify(transacaoRepository, never()).delete(any());
    }

    @Test
    void listarComFiltroAbertaTrueRetornaSoAbertas() {
        TransacaoTransporte aberta = new TransacaoTransporte(caminhao, tipoGrao, filial);
        when(transacaoRepository.findByDataHoraFimIsNull()).thenReturn(List.of(aberta));

        assertThat(service.listar(true)).containsExactly(aberta);
    }

    @Test
    void listarSemFiltroRetornaTodas() {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        when(transacaoRepository.findAll()).thenReturn(List.of(transacao));

        assertThat(service.listar(null)).containsExactly(transacao);
    }
}
