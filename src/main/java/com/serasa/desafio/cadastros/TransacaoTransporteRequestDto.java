package com.serasa.desafio.cadastros;

import jakarta.validation.constraints.NotNull;

public record TransacaoTransporteRequestDto(
    @NotNull Long caminhaoId,
    @NotNull Long tipoGraoId,
    @NotNull Long filialId
) {
}
