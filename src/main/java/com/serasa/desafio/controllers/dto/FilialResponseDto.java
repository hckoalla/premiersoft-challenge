package com.serasa.desafio.controllers.dto;

import com.serasa.desafio.entities.Filial;

public record FilialResponseDto(Long id, String nome, String cidade, String uf) {

    public static FilialResponseDto de(Filial filial) {
        return new FilialResponseDto(filial.getId(), filial.getNome(), filial.getCidade(), filial.getUf());
    }
}
