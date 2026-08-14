package com.serasa.desafio.controllers;

import com.serasa.desafio.services.dto.RelatorioVolumeDto;
import com.serasa.desafio.services.RelatorioVolumeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios/volume")
public class RelatorioVolumeController {

    private final RelatorioVolumeService relatorioVolumeService;

    public RelatorioVolumeController(RelatorioVolumeService relatorioVolumeService) {
        this.relatorioVolumeService = relatorioVolumeService;
    }

    @GetMapping
    public List<RelatorioVolumeDto> listar(
        @RequestParam(required = false) Long filialId,
        @RequestParam(required = false) Long balancaId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dataInicio,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dataFim
    ) {
        return relatorioVolumeService.gerar(filialId, balancaId, dataInicio, dataFim);
    }
}
