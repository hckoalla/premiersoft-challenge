package com.serasa.desafio.controllers;

import com.serasa.desafio.entities.Balanca;
import com.serasa.desafio.controllers.dto.BalancaRequestDto;
import com.serasa.desafio.controllers.dto.BalancaResponseDto;
import com.serasa.desafio.services.BalancaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/balancas")
public class BalancaController {

    private final BalancaService balancaService;

    public BalancaController(BalancaService balancaService) {
        this.balancaService = balancaService;
    }

    @PostMapping
    public ResponseEntity<BalancaResponseDto> criar(@Valid @RequestBody BalancaRequestDto request) {
        Balanca balanca = balancaService.criar(request.codigo(), request.tara(), request.filialId());
        return ResponseEntity.created(URI.create("/api/balancas/" + balanca.getId()))
            .body(BalancaResponseDto.de(balanca));
    }

    @GetMapping
    public List<BalancaResponseDto> listar() {
        return balancaService.listar().stream().map(BalancaResponseDto::de).toList();
    }

    @GetMapping("/{id}")
    public BalancaResponseDto buscarPorId(@PathVariable Long id) {
        return BalancaResponseDto.de(balancaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public BalancaResponseDto atualizar(@PathVariable Long id, @Valid @RequestBody BalancaRequestDto request) {
        Balanca balanca = balancaService.atualizar(id, request.codigo(), request.tara(), request.filialId());
        return BalancaResponseDto.de(balanca);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        balancaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
