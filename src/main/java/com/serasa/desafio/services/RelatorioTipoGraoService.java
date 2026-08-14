package com.serasa.desafio.services;

import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.repositories.AgregadoPesagemPorTipoGrao;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.repositories.TipoGraoRepository;
import com.serasa.desafio.services.dto.RelatorioTipoGraoDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RelatorioTipoGraoService {

    private final TipoGraoRepository tipoGraoRepository;
    private final PesagemRepository pesagemRepository;
    private final CalculadoraMargem calculadoraMargem = new CalculadoraMargem();

    public RelatorioTipoGraoService(TipoGraoRepository tipoGraoRepository, PesagemRepository pesagemRepository) {
        this.tipoGraoRepository = tipoGraoRepository;
        this.pesagemRepository = pesagemRepository;
    }

    public List<RelatorioTipoGraoDto> gerar() {
        List<TipoGrao> tipos = tipoGraoRepository.findAll();
        Map<Long, AgregadoPesagemPorTipoGrao> agregados = pesagemRepository.agregarPorTipoGrao().stream()
            .collect(Collectors.toMap(AgregadoPesagemPorTipoGrao::tipoGraoId, agregado -> agregado));

        List<Double> quantidades = tipos.stream()
            .map(tipoGrao -> quantidadeDisponivel(tipoGrao, agregados))
            .toList();
        double quantidadeMinima = quantidades.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double quantidadeMaxima = quantidades.stream().mapToDouble(Double::doubleValue).max().orElse(0);

        return tipos.stream()
            .map(tipoGrao -> montar(tipoGrao, agregados, quantidadeMinima, quantidadeMaxima))
            .toList();
    }

    private RelatorioTipoGraoDto montar(
        TipoGrao tipoGrao,
        Map<Long, AgregadoPesagemPorTipoGrao> agregados,
        double quantidadeMinima,
        double quantidadeMaxima
    ) {
        double quantidadeDisponivel = quantidadeDisponivel(tipoGrao, agregados);
        double custoTotalComprado = custoTotalComprado(tipoGrao, agregados);
        double margem = calculadoraMargem.calcular(quantidadeDisponivel, quantidadeMinima, quantidadeMaxima);
        double precoVendaSugerido = tipoGrao.getPrecoCompraPorTonelada() * (1 + margem);

        return new RelatorioTipoGraoDto(
            tipoGrao.getNome(),
            tipoGrao.getPrecoCompraPorTonelada(),
            quantidadeDisponivel,
            margem,
            precoVendaSugerido,
            custoTotalComprado
        );
    }

    private double quantidadeDisponivel(TipoGrao tipoGrao, Map<Long, AgregadoPesagemPorTipoGrao> agregados) {
        AgregadoPesagemPorTipoGrao agregado = agregados.get(tipoGrao.getId());
        return agregado == null ? 0.0 : agregado.somaPesoLiquido();
    }

    private double custoTotalComprado(TipoGrao tipoGrao, Map<Long, AgregadoPesagemPorTipoGrao> agregados) {
        AgregadoPesagemPorTipoGrao agregado = agregados.get(tipoGrao.getId());
        return agregado == null ? 0.0 : agregado.somaCustoDaCarga();
    }
}
