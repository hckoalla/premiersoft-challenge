package com.serasa.desafio.controllers.dto;

import jakarta.validation.constraints.NotNull;

public record TransacaoTransporteRequestDto(
    @NotNull Long caminhaoId,
    @NotNull Long tipoGraoId,
    @NotNull Long filialId
) {
}
