package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.GrupoBolao;
import java.util.List;

public interface LigaService {
    void sincronizarCampeonatos(Long adminId);
    Campeonato alternarAtivacaoCampeonato(String id, boolean ativo, Long adminId);
    GrupoBolao criarGrupo(GrupoBolao grupo, Long criadorId);
}