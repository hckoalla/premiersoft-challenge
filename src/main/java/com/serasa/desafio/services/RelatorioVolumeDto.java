package com.serasa.desafio.services;

public record RelatorioVolumeDto(
    String filialNome,
    String balancaCodigo,
    Double pesoLiquidoTotal,
    Long quantidadePesagens
) {
}
