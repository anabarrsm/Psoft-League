package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoResponseDTO;
import com.ufcg.psoft.project.exception.ConfiguracaoJaExisteException;
import com.ufcg.psoft.project.exception.ConfiguracaoNaoEncontradaException;
import com.ufcg.psoft.project.exception.GrupoNaoEncontradoException;
import com.ufcg.psoft.project.exception.UsuarioNaoOrganizadorException;
import com.ufcg.psoft.project.model.ConfiguracaoPontuacao;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.ConfiguracaoPontuacaoRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;

import org.springframework.stereotype.Service;

@Service
public class ConfiguracaoPontuacaoService {

    private final ConfiguracaoPontuacaoRepository configuracaoRepository;
    private final GrupoBolaoRepository grupoRepository;

    public ConfiguracaoPontuacaoService(
            ConfiguracaoPontuacaoRepository configuracaoRepository,
            GrupoBolaoRepository grupoRepository) {

        this.configuracaoRepository = configuracaoRepository;
        this.grupoRepository = grupoRepository;
    }

    public ConfiguracaoPontuacaoResponseDTO criar(
            Long grupoId,
            Usuario usuario,
            ConfiguracaoPontuacaoRequestDTO dto) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        validarOrganizador(grupo, usuario);

        if (configuracaoRepository.existsByGrupo(grupo)) {
            throw new ConfiguracaoJaExisteException();
        }

        ConfiguracaoPontuacao configuracao =
                new ConfiguracaoPontuacao(
                        grupo,
                        dto.pontosVencedor(),
                        dto.pontosEmpate(),
                        dto.pontosPlacarExato(),
                        dto.bonusRodada(),
                        dto.bonusMataMata());

        configuracao = configuracaoRepository.save(configuracao);

        return toDTO(configuracao);
    }

    public ConfiguracaoPontuacaoResponseDTO atualizar(
            Long grupoId,
            Usuario usuario,
            ConfiguracaoPontuacaoRequestDTO dto) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        validarOrganizador(grupo, usuario);

        ConfiguracaoPontuacao configuracao =
        configuracaoRepository.findByGrupo(grupo)
                .orElseThrow(ConfiguracaoNaoEncontradaException::new);

        configuracao.atualizar(
                dto.pontosVencedor(),
                dto.pontosEmpate(),
                dto.pontosPlacarExato(),
                dto.bonusRodada(),
                dto.bonusMataMata());

        configuracaoRepository.save(configuracao);

        return toDTO(configuracao);
    }

    public ConfiguracaoPontuacaoResponseDTO buscar(Long grupoId) {

        GrupoBolao grupo = grupoRepository.findById(grupoId)
                .orElseThrow(GrupoNaoEncontradoException::new);

        ConfiguracaoPontuacao configuracao =
                configuracaoRepository.findByGrupo(grupo)
                        .orElseThrow(ConfiguracaoNaoEncontradaException::new);

        return toDTO(configuracao);
    }

    private void validarOrganizador(
            GrupoBolao grupo,
            Usuario usuario) {

        if (!grupo.getCriador().getId().equals(usuario.getId())) {
            throw new UsuarioNaoOrganizadorException();
        }
    }

    private ConfiguracaoPontuacaoResponseDTO toDTO(
            ConfiguracaoPontuacao configuracao) {

        return new ConfiguracaoPontuacaoResponseDTO(
                configuracao.getId(),
                configuracao.getPontosVencedor(),
                configuracao.getPontosEmpate(),
                configuracao.getPontosPlacarExato(),
                configuracao.getBonusRodada(),
                configuracao.getBonusMataMata());
    }
}