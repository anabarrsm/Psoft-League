package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.Campeonato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampeonatoRepository extends JpaRepository<Campeonato, String> {
}