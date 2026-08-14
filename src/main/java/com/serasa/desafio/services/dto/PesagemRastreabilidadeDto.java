package com.serasa.desafio.services.dto;

public record PesagemRastreabilidadeDto(
    Double pesoBrutoEstabilizado,
    Double tara,
    Double pesoLiquido,
    Double custoDaCarga
) {
}
