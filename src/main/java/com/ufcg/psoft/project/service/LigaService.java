package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Convite;
import java.util.List;

public interface LigaService {
    void sincronizarCampeonatos(Long adminId);
    Campeonato alternarAtivacaoCampeonato(String id, boolean ativo, Long adminId);
    GrupoBolao criarGrupo(GrupoBolao grupo, Long criadorId);
    Convite convidarUsuario(String grupoId, String emailConvidado, Long organizadorId);
    List<Convite> listarConvitesPendentes(Long usuarioId);
    void entrarEmGrupoPublico(String grupoId, Long usuarioId);
}