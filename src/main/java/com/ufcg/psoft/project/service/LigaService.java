package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Convite; // Necessário para a US4
import java.util.List;

public interface LigaService {
    
    //  US1 - Gerência de Campeonatos
    void sincronizarCampeonatos(Long adminId);
    Campeonato alternarAtivacaoCampeonato(String id, boolean ativo, Long adminId);
    
    //  US3 - Criação de Grupos de Bolão
    GrupoBolao criarGrupo(GrupoBolao grupo, Long criadorId);
    
    //  US4 - Convites para Grupos Privados
    Convite convidarUsuario(String grupoId, String emailConvidado, Long organizadorId);
    List<Convite> listarConvitesPendentes(Long usuarioId);
    
    //  US5 - Entrada em Grupos Públicos
    void entrarEmGrupoPublico(String grupoId, Long usuarioId);
}