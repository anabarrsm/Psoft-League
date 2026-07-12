package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Partida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartidaRepository
        extends JpaRepository<Partida, Long> {

    List<Partida> findByCampeonato(Campeonato campeonato);

}