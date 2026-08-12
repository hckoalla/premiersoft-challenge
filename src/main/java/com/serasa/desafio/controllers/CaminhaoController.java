package com.serasa.desafio.controllers;

import com.serasa.desafio.controllers.dto.CaminhaoRequestDto;
import com.serasa.desafio.controllers.dto.CaminhaoResponseDto;
import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.services.CaminhaoService;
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
@RequestMapping("/api/caminhoes")
public class CaminhaoController {

    private final CaminhaoService caminhaoService;

    public CaminhaoController(CaminhaoService caminhaoService) {
        this.caminhaoService = caminhaoService;
    }

    @PostMapping
    public ResponseEntity<CaminhaoResponseDto> criar(@Valid @RequestBody CaminhaoRequestDto request) {
        Caminhao caminhao = caminhaoService.criar(request.placa());
        return ResponseEntity.created(URI.create("/api/caminhoes/" + caminhao.getId()))
            .body(CaminhaoResponseDto.de(caminhao));
    }

    @GetMapping
    public List<CaminhaoResponseDto> listar() {
        return caminhaoService.listar().stream().map(CaminhaoResponseDto::de).toList();
    }

    @GetMapping("/{id}")
    public CaminhaoResponseDto buscarPorId(@PathVariable Long id) {
        return CaminhaoResponseDto.de(caminhaoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public CaminhaoResponseDto atualizar(@PathVariable Long id, @Valid @RequestBody CaminhaoRequestDto request) {
        Caminhao caminhao = caminhaoService.atualizar(id, request.placa());
        return CaminhaoResponseDto.de(caminhao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        caminhaoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
