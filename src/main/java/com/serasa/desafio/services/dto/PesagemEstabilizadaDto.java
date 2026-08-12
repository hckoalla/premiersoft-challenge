package com.serasa.desafio.services.dto;

import java.time.Instant;

public record PesagemEstabilizadaDto(String idBalanca, String placa, double pesoBruto, Instant dataHora) {}
