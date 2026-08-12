package com.serasa.desafio.controllers.dto;

import com.serasa.desafio.entities.TipoGrao;

public record TipoGraoResponseDto(Long id, String nome, Double precoCompraPorTonelada) {

    public static TipoGraoResponseDto de(TipoGrao tipoGrao) {
        return new TipoGraoResponseDto(tipoGrao.getId(), tipoGrao.getNome(), tipoGrao.getPrecoCompraPorTonelada());
    }
}
