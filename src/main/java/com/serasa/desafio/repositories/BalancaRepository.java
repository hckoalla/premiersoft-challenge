package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Balanca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BalancaRepository extends JpaRepository<Balanca, Long> {

    Optional<Balanca> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    Optional<Balanca> findByToken(String token);
}
