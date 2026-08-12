package com.serasa.desafio.controllers;

import com.serasa.desafio.controllers.dto.FilialRequestDto;
import com.serasa.desafio.controllers.dto.FilialResponseDto;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.services.FilialService;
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
@RequestMapping("/api/filiais")
public class FilialController {

    private final FilialService filialService;

    public FilialController(FilialService filialService) {
        this.filialService = filialService;
    }

    @PostMapping
    public ResponseEntity<FilialResponseDto> criar(@Valid @RequestBody FilialRequestDto request) {
        Filial filial = filialService.criar(request.nome(), request.cidade(), request.uf());
        return ResponseEntity.created(URI.create("/api/filiais/" + filial.getId()))
            .body(FilialResponseDto.de(filial));
    }

    @GetMapping
    public List<FilialResponseDto> listar() {
        return filialService.listar().stream().map(FilialResponseDto::de).toList();
    }

    @GetMapping("/{id}")
    public FilialResponseDto buscarPorId(@PathVariable Long id) {
        return FilialResponseDto.de(filialService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public FilialResponseDto atualizar(@PathVariable Long id, @Valid @RequestBody FilialRequestDto request) {
        Filial filial = filialService.atualizar(id, request.nome(), request.cidade(), request.uf());
        return FilialResponseDto.de(filial);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        filialService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
