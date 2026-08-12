package com.serasa.desafio.controllers;

import com.serasa.desafio.controllers.dto.TransacaoTransporteRequestDto;
import com.serasa.desafio.controllers.dto.TransacaoTransporteResponseDto;
import com.serasa.desafio.services.TransacaoTransporteService;
import com.serasa.desafio.entities.TransacaoTransporte;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes-transporte")
public class TransacaoTransporteController {

    private final TransacaoTransporteService transacaoService;

    public TransacaoTransporteController(TransacaoTransporteService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping
    public ResponseEntity<TransacaoTransporteResponseDto> criar(@Valid @RequestBody TransacaoTransporteRequestDto request) {
        TransacaoTransporte transacao = transacaoService.criar(request.caminhaoId(), request.tipoGraoId(), request.filialId());
        return ResponseEntity.created(URI.create("/api/transacoes-transporte/" + transacao.getId()))
            .body(TransacaoTransporteResponseDto.de(transacao));
    }

    @GetMapping
    public List<TransacaoTransporteResponseDto> listar(@RequestParam(required = false) Boolean aberta) {
        return transacaoService.listar(aberta).stream().map(TransacaoTransporteResponseDto::de).toList();
    }

    @GetMapping("/{id}")
    public TransacaoTransporteResponseDto buscarPorId(@PathVariable Long id) {
        return TransacaoTransporteResponseDto.de(transacaoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public TransacaoTransporteResponseDto atualizar(@PathVariable Long id, @Valid @RequestBody TransacaoTransporteRequestDto request) {
        TransacaoTransporte transacao = transacaoService.atualizar(id, request.caminhaoId(), request.tipoGraoId(), request.filialId());
        return TransacaoTransporteResponseDto.de(transacao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        transacaoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
