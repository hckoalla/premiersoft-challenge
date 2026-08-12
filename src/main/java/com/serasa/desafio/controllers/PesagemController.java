package com.serasa.desafio.controllers;

import com.serasa.desafio.controllers.dto.LeituraBalancaRequestDto;
import com.serasa.desafio.services.AutenticacaoBalancaService;
import com.serasa.desafio.services.EstabilizacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/balancas")
public class PesagemController {

    private final AutenticacaoBalancaService autenticacaoBalancaService;
    private final EstabilizacaoService estabilizacaoService;

    public PesagemController(AutenticacaoBalancaService autenticacaoBalancaService, EstabilizacaoService estabilizacaoService) {
        this.autenticacaoBalancaService = autenticacaoBalancaService;
        this.estabilizacaoService = estabilizacaoService;
    }

    @PostMapping("/leituras")
    public ResponseEntity<Void> receberLeitura(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestBody LeituraBalancaRequestDto leitura
    ) {
        autenticacaoBalancaService.autenticar(authorization, leitura.idBalanca());
        estabilizacaoService.processarLeitura(leitura.idBalanca(), leitura.placa(), leitura.peso());
        return ResponseEntity.accepted().build();
    }
}
