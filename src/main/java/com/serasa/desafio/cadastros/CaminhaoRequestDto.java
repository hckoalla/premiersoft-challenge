package com.serasa.desafio.cadastros;

import jakarta.validation.constraints.NotBlank;

public record CaminhaoRequestDto(@NotBlank String placa) {
}
