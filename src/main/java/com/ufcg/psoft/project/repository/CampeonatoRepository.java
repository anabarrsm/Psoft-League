package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.Campeonato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CampeonatoRepository
        extends JpaRepository<Campeonato, String> {

    List<Campeonato> findByAtivoTrue();
}