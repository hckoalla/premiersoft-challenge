package com.serasa.desafio.core.dto;

import java.time.Instant;

public record PesagemEstabilizadaDto(String idBalanca, String placa, double pesoBruto, Instant dataHora) {}
