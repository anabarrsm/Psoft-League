package com.ufcg.psoft.project;

import com.ufcg.psoft.project.dto.*;
import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Partida;
import com.ufcg.psoft.project.model.StatusPartida;
import com.ufcg.psoft.project.repository.CampeonatoRepository;
import com.ufcg.psoft.project.repository.ClassificacaoRepository;
import com.ufcg.psoft.project.repository.PartidaRepository;
import com.ufcg.psoft.project.service.AtualizacaoResultadosService;
import com.ufcg.psoft.project.service.FootballDataClientService;
import com.ufcg.psoft.project.service.SincronizacaoPartidaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes da sincronizacao de partidas - US9")
class SincronizacaoPartidaServiceTest {

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private ClassificacaoRepository classificacaoRepository;

    @Mock
    private FootballDataClientService footballDataClient;

    @Mock
    private AtualizacaoResultadosService atualizacaoResultadosService;

    @InjectMocks
    private SincronizacaoPartidaService sincronizacaoService;

    private Campeonato campeonato;

    @BeforeEach
    void setUp() {

        campeonato = Campeonato.builder()
                .id("BSA")
                .nome("Brasileirao")
                .ativo(true)
                .build();
    }

    @Test
    @DisplayName("Deve sincronizar apenas campeonatos ativos")
    void deveSincronizarCampeonatosAtivos() {

        when(campeonatoRepository.findByAtivoTrue())
                .thenReturn(List.of(campeonato));

        when(footballDataClient.buscarPartidas("BSA"))
                .thenReturn(
                        new FootballDataMatchesResponseDTO(
                                List.of()
                        )
                );

        when(footballDataClient.buscarClassificacao("BSA"))
                .thenReturn(
                        new FootballDataStandingsResponseDTO(
                                List.of()
                        )
                );

        sincronizacaoService
                .sincronizarCampeonatosAtivos();

        verify(footballDataClient)
                .buscarPartidas("BSA");

        verify(footballDataClient)
                .buscarClassificacao("BSA");
    }

    @Test
    @DisplayName("Deve criar nova partida retornada pela API")
    void deveCriarNovaPartida() {

        FootballDataMatchDTO partidaDTO =
                criarPartidaDTO(
                        "SCHEDULED",
                        null,
                        null
                );

        when(footballDataClient.buscarPartidas("BSA"))
                .thenReturn(
                        new FootballDataMatchesResponseDTO(
                                List.of(partidaDTO)
                        )
                );

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.empty());

        when(partidaRepository.save(any(Partida.class)))
                .thenAnswer(
                        invocation ->
                                invocation.getArgument(0)
                );

        sincronizacaoService
                .sincronizarPartidas(campeonato);

        verify(partidaRepository)
                .save(any(Partida.class));

        verify(atualizacaoResultadosService)
                .processarMudancaPartida(
                        any(Partida.class)
                );
    }

    @Test
    @DisplayName("Deve atualizar resultado de partida existente")
    void deveAtualizarResultadoPartidaExistente() {

        Partida partidaExistente =
                Partida.builder()
                        .idApi(100L)
                        .timeMandante("Time A")
                        .timeVisitante("Time B")
                        .dataHora(
                                LocalDateTime.of(
                                        2026,
                                        7,
                                        15,
                                        20,
                                        0
                                )
                        )
                        .status(StatusPartida.AGENDADA)
                        .campeonato(campeonato)
                        .build();

        FootballDataMatchDTO partidaDTO =
                criarPartidaDTO(
                        "FINISHED",
                        2,
                        1
                );

        when(footballDataClient.buscarPartidas("BSA"))
                .thenReturn(
                        new FootballDataMatchesResponseDTO(
                                List.of(partidaDTO)
                        )
                );

        when(partidaRepository.findById(100L))
                .thenReturn(
                        Optional.of(partidaExistente)
                );

        when(partidaRepository.save(any(Partida.class)))
                .thenAnswer(
                        invocation ->
                                invocation.getArgument(0)
                );

        sincronizacaoService
                .sincronizarPartidas(campeonato);

        assertEquals(
                StatusPartida.FINALIZADA,
                partidaExistente.getStatus()
        );

        assertEquals(
                2,
                partidaExistente.getGolsMandante()
        );

        assertEquals(
                1,
                partidaExistente.getGolsVisitante()
        );

        verify(atualizacaoResultadosService)
                .processarMudancaPartida(
                        partidaExistente
                );
    }

    private FootballDataMatchDTO criarPartidaDTO(
            String status,
            Integer golsMandante,
            Integer golsVisitante) {

        FootballDataTeamDTO mandante =
                new FootballDataTeamDTO(
                        1L,
                        "Time A",
                        "Time A",
                        "TMA"
                );

        FootballDataTeamDTO visitante =
                new FootballDataTeamDTO(
                        2L,
                        "Time B",
                        "Time B",
                        "TMB"
                );

        FootballDataFullTimeDTO placar =
                new FootballDataFullTimeDTO(
                        golsMandante,
                        golsVisitante
                );

        FootballDataScoreDTO score =
                new FootballDataScoreDTO(placar);

        return new FootballDataMatchDTO(
                100L,
                "2026-07-15T20:00:00Z",
                status,
                1,
                "REGULAR_SEASON",
                mandante,
                visitante,
                score
        );
    }
}