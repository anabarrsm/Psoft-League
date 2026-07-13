package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteResponseDTO;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteInvalidaException;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteJaExisteException;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteNaoEncontradaException;
import com.ufcg.psoft.project.exception.GrupoNaoEncontradoException;
import com.ufcg.psoft.project.exception.UsuarioNaoOrganizadorException;
import com.ufcg.psoft.project.model.ConfiguracaoPalpite;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.ConfiguracaoPalpiteRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import org.springframework.stereotype.Service;

@Service
public class ConfiguracaoPalpiteService {

    private final ConfiguracaoPalpiteRepository configuracaoRepository;
    private final GrupoBolaoRepository grupoRepository;

    public ConfiguracaoPalpiteService(
            ConfiguracaoPalpiteRepository configuracaoRepository,
            GrupoBolaoRepository grupoRepository) {

        this.configuracaoRepository = configuracaoRepository;
        this.grupoRepository = grupoRepository;
    }

    public ConfiguracaoPalpiteResponseDTO criar(
            Long grupoId,
            Usuario usuario,
            ConfiguracaoPalpiteRequestDTO dto) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        validarOrganizador(grupo, usuario);

        if (configuracaoRepository.existsByGrupo(grupo)) {
            throw new ConfiguracaoPalpiteJaExisteException();
        }

        validarRegras(dto);

        ConfiguracaoPalpite configuracao =
                new ConfiguracaoPalpite(
                        grupo,
                        dto.minutosAbertura(),
                        dto.minutosFechamento()
                );

        configuracao = configuracaoRepository.save(configuracao);

        return toDTO(configuracao);
    }

    public ConfiguracaoPalpiteResponseDTO atualizar(
            Long grupoId,
            Usuario usuario,
            ConfiguracaoPalpiteRequestDTO dto) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        validarOrganizador(grupo, usuario);

        validarRegras(dto);

        ConfiguracaoPalpite configuracao =
                configuracaoRepository.findByGrupo(grupo)
                        .orElseThrow(
                                ConfiguracaoPalpiteNaoEncontradaException::new
                        );

        configuracao.atualizar(
                dto.minutosAbertura(),
                dto.minutosFechamento()
        );

        configuracaoRepository.save(configuracao);

        return toDTO(configuracao);
    }

    public ConfiguracaoPalpiteResponseDTO buscar(Long grupoId) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        ConfiguracaoPalpite configuracao =
                configuracaoRepository.findByGrupo(grupo)
                        .orElseThrow(
                                ConfiguracaoPalpiteNaoEncontradaException::new
                        );

        return toDTO(configuracao);
    }

    private void validarOrganizador(
            GrupoBolao grupo,
            Usuario usuario) {

        if (!grupo.getCriador().getId().equals(usuario.getId())) {
            throw new UsuarioNaoOrganizadorException();
        }
    }

    private void validarRegras(
            ConfiguracaoPalpiteRequestDTO dto) {

        if (dto.minutosAbertura() <= dto.minutosFechamento()) {
            throw new ConfiguracaoPalpiteInvalidaException();
        }
    }

    private ConfiguracaoPalpiteResponseDTO toDTO(
            ConfiguracaoPalpite configuracao) {

        return new ConfiguracaoPalpiteResponseDTO(
                configuracao.getId(),
                configuracao.getGrupo().getId(),
                configuracao.getMinutosAbertura(),
                configuracao.getMinutosFechamento()
        );
    }
}