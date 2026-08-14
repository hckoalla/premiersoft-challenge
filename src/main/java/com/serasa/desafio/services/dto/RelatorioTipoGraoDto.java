package com.serasa.desafio.services.dto;

public record RelatorioTipoGraoDto(
    String nome,
    Double precoCompraPorTonelada,
    Double quantidadeDisponivel,
    Double margemAplicada,
    Double precoVendaSugerido,
    Double custoTotalComprado
) {
}
