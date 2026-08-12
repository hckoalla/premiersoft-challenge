package com.serasa.desafio.services;

public record PesagemRastreabilidadeDto(
    Double pesoBrutoEstabilizado,
    Double tara,
    Double pesoLiquido,
    Double custoDaCarga
) {
}
