package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Pesagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PesagemRepository extends JpaRepository<Pesagem, Long> {

    @Query("""
        SELECT new com.serasa.desafio.repositories.AgregadoPesagemPorTipoGrao(
            p.transacaoTransporte.tipoGrao.id, SUM(p.pesoLiquido), SUM(p.custoDaCarga))
        FROM Pesagem p
        GROUP BY p.transacaoTransporte.tipoGrao.id
        """)
    List<AgregadoPesagemPorTipoGrao> agregarPorTipoGrao();
}
