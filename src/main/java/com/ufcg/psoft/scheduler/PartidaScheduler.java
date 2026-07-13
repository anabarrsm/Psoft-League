package com.ufcg.psoft.scheduler;

import com.ufcg.psoft.project.service.SincronizacaoPartidaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PartidaScheduler {

    private final SincronizacaoPartidaService sincronizacaoService;

    public PartidaScheduler(
            SincronizacaoPartidaService sincronizacaoService) {

        this.sincronizacaoService = sincronizacaoService;
    }

    @Scheduled(
            fixedDelayString =
                    "${football-data.sync-delay-ms}",
            initialDelayString =
                    "${football-data.initial-delay-ms}"
    )
    public void executarSincronizacao() {

        sincronizacaoService
                .sincronizarCampeonatosAtivos();
    }
}