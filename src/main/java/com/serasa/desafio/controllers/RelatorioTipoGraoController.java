package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.RelatorioTipoGraoDto;
import com.serasa.desafio.services.RelatorioTipoGraoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios/tipos-grao")
public class RelatorioTipoGraoController {

    private final RelatorioTipoGraoService relatorioTipoGraoService;

    public RelatorioTipoGraoController(RelatorioTipoGraoService relatorioTipoGraoService) {
        this.relatorioTipoGraoService = relatorioTipoGraoService;
    }

    @GetMapping
    public List<RelatorioTipoGraoDto> listar() {
        return relatorioTipoGraoService.gerar();
    }
}
