package com.serasa.desafio.services;

public record RelatorioTipoGraoDto(
    String nome,
    Double precoCompraPorTonelada,
    Double quantidadeDisponivel,
    Double margemAplicada,
    Double precoVendaSugerido,
    Double custoTotalComprado
) {
}
