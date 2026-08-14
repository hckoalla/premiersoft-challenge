package com.serasa.desafio.services.dto;

public record RelatorioVolumeDto(
    String filialNome,
    String balancaCodigo,
    Double pesoLiquidoTotal,
    Long quantidadePesagens
) {
}
