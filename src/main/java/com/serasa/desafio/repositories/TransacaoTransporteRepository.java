package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.TransacaoTransporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransacaoTransporteRepository extends JpaRepository<TransacaoTransporte, Long> {

    Optional<TransacaoTransporte> findByCaminhao_PlacaAndDataHoraFimIsNull(String placa);

    boolean existsByCaminhaoAndDataHoraFimIsNull(Caminhao caminhao);

    List<TransacaoTransporte> findByDataHoraFimIsNull();

    List<TransacaoTransporte> findByDataHoraFimIsNotNull();

    List<TransacaoTransporte> findByCaminhao_PlacaOrderByDataHoraInicioAsc(String placa);
}
