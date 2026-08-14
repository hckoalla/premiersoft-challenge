package com.serasa.desafio.services;

import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.services.dto.RelatorioVolumeDto;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class RelatorioVolumeService {

    private final PesagemRepository pesagemRepository;

    public RelatorioVolumeService(PesagemRepository pesagemRepository) {
        this.pesagemRepository = pesagemRepository;
    }

    public List<RelatorioVolumeDto> gerar(Long filialId, Long balancaId, Instant dataInicio, Instant dataFim) {
        return pesagemRepository.agregarVolumePorFilialBalanca(filialId, balancaId, dataInicio, dataFim).stream()
            .map(agregado -> new RelatorioVolumeDto(
                agregado.filialNome(),
                agregado.balancaCodigo(),
                agregado.pesoLiquidoTotal(),
                agregado.quantidadePesagens()))
            .toList();
    }
}
