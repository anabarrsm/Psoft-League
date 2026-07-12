package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Palpite;
import com.ufcg.psoft.project.model.Partida;
import com.ufcg.psoft.project.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PalpiteRepository extends JpaRepository<Palpite, Long> {

    boolean existsByUsuarioAndGrupoAndPartida(
            Usuario usuario,
            GrupoBolao grupo,
            Partida partida
    );

    List<Palpite> findByGrupo(GrupoBolao grupo);

    List<Palpite> findByUsuario(Usuario usuario);

    Optional<Palpite> findById(Long id);

}