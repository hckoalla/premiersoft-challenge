package com.serasa.desafio.services.dto;

import java.time.Instant;

public record RelatorioRastreabilidadeCaminhaoDto(
    String tipoGraoNome,
    String filialOrigemNome,
    Instant dataHoraInicio,
    Instant dataHoraFim,
    PesagemRastreabilidadeDto pesagem
) {
}
