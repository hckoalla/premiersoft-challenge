package com.serasa.desafio.cadastros;

public record CaminhaoResponseDto(Long id, String placa) {

    public static CaminhaoResponseDto de(Caminhao caminhao) {
        return new CaminhaoResponseDto(caminhao.getId(), caminhao.getPlaca());
    }
}
