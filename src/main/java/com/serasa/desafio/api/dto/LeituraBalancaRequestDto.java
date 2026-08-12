package com.serasa.desafio.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LeituraBalancaRequestDto(
    @JsonProperty("id") String idBalanca,
    @JsonProperty("plate") String placa,
    @JsonProperty("weight") double peso
) {}
