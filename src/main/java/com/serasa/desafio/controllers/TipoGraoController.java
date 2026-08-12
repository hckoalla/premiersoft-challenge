package com.serasa.desafio.controllers;

import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.controllers.dto.TipoGraoRequestDto;
import com.serasa.desafio.controllers.dto.TipoGraoResponseDto;
import com.serasa.desafio.services.TipoGraoService;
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
@RequestMapping("/api/tipos-grao")
public class TipoGraoController {

    private final TipoGraoService tipoGraoService;

    public TipoGraoController(TipoGraoService tipoGraoService) {
        this.tipoGraoService = tipoGraoService;
    }

    @PostMapping
    public ResponseEntity<TipoGraoResponseDto> criar(@Valid @RequestBody TipoGraoRequestDto request) {
        TipoGrao tipoGrao = tipoGraoService.criar(request.nome(), request.precoCompraPorTonelada());
        return ResponseEntity.created(URI.create("/api/tipos-grao/" + tipoGrao.getId()))
            .body(TipoGraoResponseDto.de(tipoGrao));
    }

    @GetMapping
    public List<TipoGraoResponseDto> listar() {
        return tipoGraoService.listar().stream().map(TipoGraoResponseDto::de).toList();
    }

    @GetMapping("/{id}")
    public TipoGraoResponseDto buscarPorId(@PathVariable Long id) {
        return TipoGraoResponseDto.de(tipoGraoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public TipoGraoResponseDto atualizar(@PathVariable Long id, @Valid @RequestBody TipoGraoRequestDto request) {
        TipoGrao tipoGrao = tipoGraoService.atualizar(id, request.nome(), request.precoCompraPorTonelada());
        return TipoGraoResponseDto.de(tipoGrao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        tipoGraoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
