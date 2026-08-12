package com.serasa.desafio.controllers.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LeituraBalancaRequestDto(
    @JsonProperty("id") String idBalanca,
    @JsonProperty("plate") String placa,
    @JsonProperty("weight") double peso
) {}
