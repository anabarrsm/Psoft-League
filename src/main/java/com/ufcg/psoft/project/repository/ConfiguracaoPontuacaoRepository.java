package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.ConfiguracaoPontuacao;
import com.ufcg.psoft.project.model.GrupoBolao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracaoPontuacaoRepository
        extends JpaRepository<ConfiguracaoPontuacao, Long> {

    Optional<ConfiguracaoPontuacao> findByGrupo(
            GrupoBolao grupo
    );

    boolean existsByGrupo(
            GrupoBolao grupo
    );
}