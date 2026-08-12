package com.serasa.desafio.cadastros;

public record TipoGraoResponseDto(Long id, String nome, Double precoCompraPorTonelada) {

    public static TipoGraoResponseDto de(TipoGrao tipoGrao) {
        return new TipoGraoResponseDto(tipoGrao.getId(), tipoGrao.getNome(), tipoGrao.getPrecoCompraPorTonelada());
    }
}
