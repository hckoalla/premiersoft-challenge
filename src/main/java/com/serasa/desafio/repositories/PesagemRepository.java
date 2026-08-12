package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Pesagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface PesagemRepository extends JpaRepository<Pesagem, Long> {

    @Query("""
        SELECT new com.serasa.desafio.repositories.AgregadoPesagemPorTipoGrao(
            p.transacaoTransporte.tipoGrao.id, SUM(p.pesoLiquido), SUM(p.custoDaCarga))
        FROM Pesagem p
        GROUP BY p.transacaoTransporte.tipoGrao.id
        """)
    List<AgregadoPesagemPorTipoGrao> agregarPorTipoGrao();

    @Query("""
        SELECT new com.serasa.desafio.repositories.AgregadoVolumePorFilialBalanca(
            b.filial.id, b.filial.nome, b.id, b.codigo, SUM(p.pesoLiquido), COUNT(p))
        FROM Pesagem p
        JOIN p.balanca b
        WHERE (:filialId IS NULL OR b.filial.id = :filialId)
          AND (:balancaId IS NULL OR b.id = :balancaId)
          AND (:dataInicio IS NULL OR p.dataHora >= :dataInicio)
          AND (:dataFim IS NULL OR p.dataHora <= :dataFim)
        GROUP BY b.filial.id, b.filial.nome, b.id, b.codigo
        """)
    List<AgregadoVolumePorFilialBalanca> agregarVolumePorFilialBalanca(
        @Param("filialId") Long filialId,
        @Param("balancaId") Long balancaId,
        @Param("dataInicio") Instant dataInicio,
        @Param("dataFim") Instant dataFim);

    List<Pesagem> findByTransacaoTransporte_IdIn(List<Long> transacaoTransporteIds);
}
