package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.*;
import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Classificacao;
import com.ufcg.psoft.project.model.Partida;
import com.ufcg.psoft.project.model.StatusPartida;
import com.ufcg.psoft.project.repository.CampeonatoRepository;
import com.ufcg.psoft.project.repository.ClassificacaoRepository;
import com.ufcg.psoft.project.repository.PartidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class SincronizacaoPartidaService {

    private final CampeonatoRepository campeonatoRepository;

    private final PartidaRepository partidaRepository;

    private final ClassificacaoRepository classificacaoRepository;

    private final FootballDataClientService footballDataClient;

    private final AtualizacaoResultadosService atualizacaoResultadosService;

    public SincronizacaoPartidaService(
            CampeonatoRepository campeonatoRepository,
            PartidaRepository partidaRepository,
            ClassificacaoRepository classificacaoRepository,
            FootballDataClientService footballDataClient,
            AtualizacaoResultadosService atualizacaoResultadosService) {

        this.campeonatoRepository = campeonatoRepository;
        this.partidaRepository = partidaRepository;
        this.classificacaoRepository = classificacaoRepository;
        this.footballDataClient = footballDataClient;
        this.atualizacaoResultadosService =
                atualizacaoResultadosService;
    }

    @Transactional
    public void sincronizarCampeonatosAtivos() {

        List<Campeonato> campeonatosAtivos =
                campeonatoRepository.findByAtivoTrue();

        for (Campeonato campeonato : campeonatosAtivos) {

            sincronizarPartidas(campeonato);
            sincronizarClassificacao(campeonato);
        }
    }

    @Transactional
    public void sincronizarPartidas(Campeonato campeonato) {

        FootballDataMatchesResponseDTO response =
                footballDataClient.buscarPartidas(
                        campeonato.getId()
                );

        if (response == null || response.matches() == null) {
            return;
        }

        for (FootballDataMatchDTO dto : response.matches()) {
            persistirPartida(campeonato, dto);
        }
    }

    @Transactional
    public void sincronizarClassificacao(
            Campeonato campeonato) {

        FootballDataStandingsResponseDTO response =
                footballDataClient.buscarClassificacao(
                        campeonato.getId()
                );

        if (response == null || response.standings() == null) {
            return;
        }

        for (FootballDataStandingDTO standing :
                response.standings()) {

            if (standing.table() == null) {
                continue;
            }

            for (FootballDataTableEntryDTO entrada :
                    standing.table()) {

                persistirClassificacao(
                        campeonato,
                        entrada
                );
            }
        }
    }

    private void persistirPartida(
            Campeonato campeonato,
            FootballDataMatchDTO dto) {

        Partida partida = partidaRepository.findById(dto.id())
                .orElseGet(() -> Partida.builder()
                        .idApi(dto.id())
                        .campeonato(campeonato)
                        .build());

        FootballDataFullTimeDTO placar = null;

        if (dto.score() != null) {
            placar = dto.score().fullTime();
        }

        Integer golsMandante =
                placar == null ? null : placar.home();

        Integer golsVisitante =
                placar == null ? null : placar.away();

        boolean partidaAlterada = partida.atualizarDados(
                obterNomeTime(dto.homeTeam()),
                obterNomeTime(dto.awayTeam()),
                golsMandante,
                golsVisitante,
                converterData(dto.utcDate()),
                converterStatus(dto.status()),
                dto.matchday(),
                dto.stage()
        );

        Partida partidaSalva =
                partidaRepository.save(partida);

        if (partidaAlterada) {
            atualizacaoResultadosService
                    .processarMudancaPartida(partidaSalva);
        }
    }

    private void persistirClassificacao(
            Campeonato campeonato,
            FootballDataTableEntryDTO entrada) {

        if (entrada.team() == null
                || entrada.team().id() == null) {

            return;
        }

        Classificacao classificacao =
                classificacaoRepository
                        .findByCampeonatoAndTimeId(
                                campeonato,
                                entrada.team().id()
                        )
                        .orElseGet(() ->
                                Classificacao.builder()
                                        .campeonato(campeonato)
                                        .timeId(
                                                entrada.team().id()
                                        )
                                        .build()
                        );

        classificacao.atualizar(
                obterNomeTime(entrada.team()),
                entrada.position(),
                entrada.playedGames(),
                entrada.won(),
                entrada.draw(),
                entrada.lost(),
                entrada.points(),
                entrada.goalsFor(),
                entrada.goalsAgainst(),
                entrada.goalDifference()
        );

        classificacaoRepository.save(classificacao);
    }

    private String obterNomeTime(
            FootballDataTeamDTO time) {

        if (time == null || time.name() == null) {
            return "A definir";
        }

        return time.name();
    }

    private LocalDateTime converterData(
            String dataUtc) {

        if (dataUtc == null) {
            return LocalDateTime.now();
        }

        return LocalDateTime.ofInstant(
                Instant.parse(dataUtc),
                ZoneOffset.UTC
        );
    }

    private StatusPartida converterStatus(
            String statusApi) {

        if (statusApi == null) {
            return StatusPartida.AGENDADA;
        }

        return switch (statusApi) {

            case "IN_PLAY",
                 "PAUSED",
                 "LIVE" ->
                    StatusPartida.EM_ANDAMENTO;

            case "FINISHED" ->
                    StatusPartida.FINALIZADA;

            case "CANCELLED",
                 "POSTPONED",
                 "SUSPENDED" ->
                    StatusPartida.CANCELADA;

            default ->
                    StatusPartida.AGENDADA;
        };
    }
}