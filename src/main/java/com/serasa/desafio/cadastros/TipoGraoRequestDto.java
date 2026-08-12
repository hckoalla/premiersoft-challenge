package com.serasa.desafio.cadastros;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TipoGraoRequestDto(
    @NotBlank String nome,
    @NotNull @Positive Double precoCompraPorTonelada
) {
}
