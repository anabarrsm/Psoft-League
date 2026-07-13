package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.model.Partida;
import org.springframework.stereotype.Service;

@Service
public class AtualizacaoResultadosService {

    public void atualizarPontuacoes(Partida partida) {

        System.out.println(
                "[ATUALIZACAO] Pontuacoes atualizadas para a partida "
                        + partida.getIdApi()
        );
    }

    public void atualizarRankings(Partida partida) {

        System.out.println(
                "[ATUALIZACAO] Rankings atualizados para a partida "
                        + partida.getIdApi()
        );
    }

    public void atualizarEstatisticas(Partida partida) {

        System.out.println(
                "[ATUALIZACAO] Estatisticas atualizadas para a partida "
                        + partida.getIdApi()
        );
    }

    public void processarMudancaPartida(Partida partida) {

        atualizarPontuacoes(partida);
        atualizarRankings(partida);
        atualizarEstatisticas(partida);
    }
}