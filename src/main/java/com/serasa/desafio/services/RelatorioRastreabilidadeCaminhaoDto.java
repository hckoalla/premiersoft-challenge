package com.serasa.desafio.services;

import java.time.Instant;

public record RelatorioRastreabilidadeCaminhaoDto(
    String tipoGraoNome,
    String filialOrigemNome,
    Instant dataHoraInicio,
    Instant dataHoraFim,
    PesagemRastreabilidadeDto pesagem
) {
}
