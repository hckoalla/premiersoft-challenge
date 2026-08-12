package com.serasa.desafio.controllers.dto;

import com.serasa.desafio.entities.TransacaoTransporte;

import java.time.Instant;

public record TransacaoTransporteResponseDto(
    Long id,
    Long caminhaoId,
    Long tipoGraoId,
    Long filialId,
    Instant dataHoraInicio,
    Instant dataHoraFim
) {

    public static TransacaoTransporteResponseDto de(TransacaoTransporte transacao) {
        return new TransacaoTransporteResponseDto(
            transacao.getId(),
            transacao.getCaminhao().getId(),
            transacao.getTipoGrao().getId(),
            transacao.getFilial().getId(),
            transacao.getDataHoraInicio(),
            transacao.getDataHoraFim()
        );
    }
}
