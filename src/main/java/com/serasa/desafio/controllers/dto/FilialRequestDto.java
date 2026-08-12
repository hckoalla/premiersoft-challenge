package com.serasa.desafio.controllers.dto;

import jakarta.validation.constraints.NotBlank;

public record FilialRequestDto(
    @NotBlank String nome,
    @NotBlank String cidade,
    @NotBlank String uf
) {
}
