package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.PalpiteAtualizacaoRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteResponseDTO;
import com.ufcg.psoft.project.exception.*;
import com.ufcg.psoft.project.model.*;
import com.ufcg.psoft.project.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PalpiteService {

    private final PalpiteRepository palpiteRepository;
    private final UsuarioRepository usuarioRepository;
    private final GrupoBolaoRepository grupoRepository;
    private final PartidaRepository partidaRepository;
    private final ConfiguracaoPalpiteRepository configuracaoPalpiteRepository;

    public PalpiteService(
            PalpiteRepository palpiteRepository,
            UsuarioRepository usuarioRepository,
            GrupoBolaoRepository grupoRepository,
            PartidaRepository partidaRepository,
            ConfiguracaoPalpiteRepository configuracaoPalpiteRepository) {

        this.palpiteRepository = palpiteRepository;
        this.usuarioRepository = usuarioRepository;
        this.grupoRepository = grupoRepository;
        this.partidaRepository = partidaRepository;
        this.configuracaoPalpiteRepository = configuracaoPalpiteRepository;
    }

    @Transactional
    public PalpiteResponseDTO criar(
            Long grupoId,
            PalpiteRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(UsuarioNaoExisteException::new);

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        Partida partida = partidaRepository.findById(dto.partidaId())
                .orElseThrow(PartidaNaoEncontradaException::new);

        if (!grupo.getParticipantes().contains(usuario)) {
            throw new UsuarioNaoParticipaGrupoException();
        }

        if (!partida.getCampeonato().equals(grupo.getCampeonato())) {
            throw new PartidaInvalidaException();
        }

        validarPeriodoAberto(grupo, partida);

        if (palpiteRepository.existsByUsuarioAndGrupoAndPartida(
                usuario,
                grupo,
                partida)) {

            throw new PalpiteJaExisteException();
        }

        Palpite palpite = Palpite.builder()
                .usuario(usuario)
                .grupo(grupo)
                .partida(partida)
                .golsMandante(dto.golsMandante())
                .golsVisitante(dto.golsVisitante())
                .build();

        return toDTO(palpiteRepository.save(palpite));
    }

    @Transactional
    public PalpiteResponseDTO atualizar(
            Long palpiteId,
            PalpiteAtualizacaoRequestDTO dto) {

        Palpite palpite = palpiteRepository.findById(palpiteId)
                .orElseThrow(PalpiteNaoEncontradoException::new);

        validarProprietario(palpite, dto.usuarioId());

        validarPeriodoAberto(
                palpite.getGrupo(),
                palpite.getPartida()
        );

        palpite.atualizar(
                dto.golsMandante(),
                dto.golsVisitante()
        );

        return toDTO(palpiteRepository.save(palpite));
    }

    @Transactional
    public void excluir(
            Long palpiteId,
            Long usuarioId) {

        Palpite palpite = palpiteRepository.findById(palpiteId)
                .orElseThrow(PalpiteNaoEncontradoException::new);

        validarProprietario(palpite, usuarioId);

        validarPeriodoAberto(
                palpite.getGrupo(),
                palpite.getPartida()
        );

        palpiteRepository.delete(palpite);
    }

    @Transactional(readOnly = true)
    public List<PalpiteResponseDTO> listar(Long grupoId) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        return palpiteRepository.findByGrupo(grupo)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PalpiteResponseDTO buscar(Long id) {

        Palpite palpite = palpiteRepository.findById(id)
                .orElseThrow(PalpiteNaoEncontradoException::new);

        return toDTO(palpite);
    }

    private void validarProprietario(
            Palpite palpite,
            Long usuarioId) {

        if (!palpite.getUsuario().getId().equals(usuarioId)) {
            throw new UsuarioNaoProprietarioPalpiteException();
        }
    }

    private void validarPeriodoAberto(
            GrupoBolao grupo,
            Partida partida) {

        ConfiguracaoPalpite configuracao =
                configuracaoPalpiteRepository.findByGrupo(grupo)
                        .orElseGet(() -> ConfiguracaoPalpite.builder()
                                .grupo(grupo)
                                .minutosAbertura(120)
                                .minutosFechamento(0)
                                .build());

        LocalDateTime agora = LocalDateTime.now();

        LocalDateTime abertura = partida.getDataHora()
                .minusMinutes(configuracao.getMinutosAbertura());

        LocalDateTime fechamento = partida.getDataHora()
                .minusMinutes(configuracao.getMinutosFechamento());

        if (agora.isBefore(abertura) ||
                !agora.isBefore(fechamento)) {

            throw new PalpiteFechadoException();
        }
    }

    private PalpiteResponseDTO toDTO(Palpite palpite) {

        return new PalpiteResponseDTO(
                palpite.getId(),
                palpite.getUsuario().getId(),
                palpite.getGrupo().getId(),
                palpite.getPartida().getIdApi(),
                palpite.getGolsMandante(),
                palpite.getGolsVisitante()
        );
    }
}