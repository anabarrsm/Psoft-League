package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.Convite;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConviteRepository extends JpaRepository<Convite, String> {
    
    boolean existsByGrupoBolaoAndUsuarioConvidadoAndStatus(
            GrupoBolao grupoBolao, 
            Usuario usuarioConvidado, 
            Convite.StatusConvite status
    );

    List<Convite> findByUsuarioConvidadoAndStatus(
            Usuario usuarioConvidado, 
            Convite.StatusConvite status
    );
}