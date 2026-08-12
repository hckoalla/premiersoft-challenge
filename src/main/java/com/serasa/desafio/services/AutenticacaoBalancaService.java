package com.serasa.desafio.services;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.exceptions.BalancaDivergenteException;
import com.serasa.desafio.exceptions.TokenInvalidoException;
import com.serasa.desafio.repositories.BalancaRepository;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoBalancaService {

    private static final String PREFIXO_BEARER = "Bearer ";

    private final BalancaRepository balancaRepository;

    public AutenticacaoBalancaService(BalancaRepository balancaRepository) {
        this.balancaRepository = balancaRepository;
    }

    public void autenticar(String authorizationHeader, String idBalancaNoCorpo) {
        String token = extrairToken(authorizationHeader);
        Balanca balanca = balancaRepository.findByToken(token)
            .orElseThrow(() -> new TokenInvalidoException("Token de autenticação inválido"));

        if (!balanca.getCodigo().equals(idBalancaNoCorpo)) {
            throw new BalancaDivergenteException(
                "Token não corresponde à balança '" + idBalancaNoCorpo + "' informada na leitura");
        }
    }

    private String extrairToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(PREFIXO_BEARER)) {
            throw new TokenInvalidoException("Header Authorization ausente ou mal formatado");
        }
        return authorizationHeader.substring(PREFIXO_BEARER.length());
    }
}
