package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoResponseDTO;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import com.ufcg.psoft.project.service.ConfiguracaoPontuacaoService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grupos")
public class ConfiguracaoPontuacaoController {

    private final ConfiguracaoPontuacaoService configuracaoService;
    private final UsuarioRepository usuarioRepository;

    public ConfiguracaoPontuacaoController(
            ConfiguracaoPontuacaoService configuracaoService,
            UsuarioRepository usuarioRepository) {

        this.configuracaoService = configuracaoService;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Cria uma configuração de pontuação para um grupo.
     */
    @PostMapping("/{grupoId}/pontuacao")
    public ResponseEntity<ConfiguracaoPontuacaoResponseDTO> criarConfiguracao(
            @PathVariable Long grupoId,
            @RequestParam Long usuarioId,
            @Valid @RequestBody ConfiguracaoPontuacaoRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow();

        ConfiguracaoPontuacaoResponseDTO response =
                configuracaoService.criar(grupoId, usuario, dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Atualiza a configuração existente.
     */
    @PutMapping("/{grupoId}/pontuacao")
    public ResponseEntity<ConfiguracaoPontuacaoResponseDTO> atualizarConfiguracao(
            @PathVariable Long grupoId,
            @RequestParam Long usuarioId,
            @Valid @RequestBody ConfiguracaoPontuacaoRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow();

        ConfiguracaoPontuacaoResponseDTO response =
                configuracaoService.atualizar(grupoId, usuario, dto);

        return ResponseEntity.ok(response);
    }

    /**
     * Consulta a configuração de pontuação do grupo.
     */
    @GetMapping("/{grupoId}/pontuacao")
    public ResponseEntity<ConfiguracaoPontuacaoResponseDTO> buscarConfiguracao(
            @PathVariable Long grupoId) {

        ConfiguracaoPontuacaoResponseDTO response =
                configuracaoService.buscar(grupoId);

        return ResponseEntity.ok(response);
    }

}