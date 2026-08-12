package com.serasa.desafio.cadastros;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record BalancaRequestDto(
    @NotBlank String codigo,
    @NotNull @PositiveOrZero Double tara,
    @NotNull Long filialId
) {
}
