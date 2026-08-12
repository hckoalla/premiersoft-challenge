package com.serasa.desafio.controllers.dto;

import jakarta.validation.constraints.NotBlank;

public record CaminhaoRequestDto(@NotBlank String placa) {
}
