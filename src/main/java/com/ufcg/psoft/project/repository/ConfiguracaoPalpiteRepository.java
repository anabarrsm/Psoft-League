package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.ConfiguracaoPalpite;
import com.ufcg.psoft.project.model.GrupoBolao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracaoPalpiteRepository
        extends JpaRepository<ConfiguracaoPalpite, Long> {

    boolean existsByGrupo(GrupoBolao grupo);

    Optional<ConfiguracaoPalpite> findByGrupo(GrupoBolao grupo);
}