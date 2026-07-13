package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Classificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassificacaoRepository
        extends JpaRepository<Classificacao, Long> {

    Optional<Classificacao> findByCampeonatoAndTimeId(
            Campeonato campeonato,
            Long timeId
    );

    List<Classificacao> findByCampeonatoOrderByPosicaoAsc(
            Campeonato campeonato
    );
}