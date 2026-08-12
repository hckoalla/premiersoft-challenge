package com.serasa.desafio.cadastros;

public record BalancaResponseDto(Long id, String codigo, Double tara, String token, Long filialId) {

    public static BalancaResponseDto de(Balanca balanca) {
        return new BalancaResponseDto(
            balanca.getId(),
            balanca.getCodigo(),
            balanca.getTara(),
            balanca.getToken(),
            balanca.getFilial().getId()
        );
    }
}
