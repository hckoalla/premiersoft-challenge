package com.serasa.desafio.repositories;

import com.serasa.desafio.entities.Pesagem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PesagemRepository extends JpaRepository<Pesagem, Long> {
}
