package com.serasa.desafio.repositories;

public record AgregadoVolumePorFilialBalanca(
    Long filialId,
    String filialNome,
    Long balancaId,
    String balancaCodigo,
    Double pesoLiquidoTotal,
    Long quantidadePesagens
) {
}
