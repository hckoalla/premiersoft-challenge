package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.RelatorioRastreabilidadeCaminhaoDto;
import com.serasa.desafio.services.RelatorioRastreabilidadeCaminhaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios/rastreabilidade-caminhao")
public class RelatorioRastreabilidadeCaminhaoController {

    private final RelatorioRastreabilidadeCaminhaoService relatorioRastreabilidadeCaminhaoService;

    public RelatorioRastreabilidadeCaminhaoController(
        RelatorioRastreabilidadeCaminhaoService relatorioRastreabilidadeCaminhaoService
    ) {
        this.relatorioRastreabilidadeCaminhaoService = relatorioRastreabilidadeCaminhaoService;
    }

    @GetMapping
    public List<RelatorioRastreabilidadeCaminhaoDto> listar(@RequestParam String placa) {
        return relatorioRastreabilidadeCaminhaoService.gerar(placa);
    }
}
