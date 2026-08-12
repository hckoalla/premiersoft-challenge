package com.serasa.desafio.controllers.dto;

import com.serasa.desafio.entities.Caminhao;

public record CaminhaoResponseDto(Long id, String placa) {

    public static CaminhaoResponseDto de(Caminhao caminhao) {
        return new CaminhaoResponseDto(caminhao.getId(), caminhao.getPlaca());
    }
}
