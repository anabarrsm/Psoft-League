package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.PalpiteRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteResponseDTO;
import com.ufcg.psoft.project.exception.*;
import com.ufcg.psoft.project.model.*;
import com.ufcg.psoft.project.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PalpiteService {

    private final PalpiteRepository palpiteRepository;
    private final UsuarioRepository usuarioRepository;
    private final GrupoBolaoRepository grupoRepository;
    private final PartidaRepository partidaRepository;

    public PalpiteService(
            PalpiteRepository palpiteRepository,
            UsuarioRepository usuarioRepository,
            GrupoBolaoRepository grupoRepository,
            PartidaRepository partidaRepository) {

        this.palpiteRepository = palpiteRepository;
        this.usuarioRepository = usuarioRepository;
        this.grupoRepository = grupoRepository;
        this.partidaRepository = partidaRepository;
    }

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

        palpite = palpiteRepository.save(palpite);

        return toDTO(palpite);
    }

    public List<PalpiteResponseDTO> listar(Long grupoId) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        return palpiteRepository.findByGrupo(grupo)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PalpiteResponseDTO buscar(Long id) {

        Palpite palpite = palpiteRepository.findById(id)
                .orElseThrow(PalpiteNaoEncontradoException::new);

        return toDTO(palpite);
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