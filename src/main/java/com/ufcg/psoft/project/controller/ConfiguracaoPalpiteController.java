package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteResponseDTO;
import com.ufcg.psoft.project.exception.UsuarioNaoExisteException;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import com.ufcg.psoft.project.service.ConfiguracaoPalpiteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grupos")
public class ConfiguracaoPalpiteController {

    private final ConfiguracaoPalpiteService configuracaoPalpiteService;
    private final UsuarioRepository usuarioRepository;

    public ConfiguracaoPalpiteController(
            ConfiguracaoPalpiteService configuracaoPalpiteService,
            UsuarioRepository usuarioRepository) {

        this.configuracaoPalpiteService = configuracaoPalpiteService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/{grupoId}/configuracao-palpite")
    public ResponseEntity<ConfiguracaoPalpiteResponseDTO> criar(
            @PathVariable Long grupoId,
            @RequestParam Long usuarioId,
            @Valid @RequestBody ConfiguracaoPalpiteRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(UsuarioNaoExisteException::new);

        ConfiguracaoPalpiteResponseDTO response =
                configuracaoPalpiteService.criar(
                        grupoId,
                        usuario,
                        dto
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{grupoId}/configuracao-palpite")
    public ResponseEntity<ConfiguracaoPalpiteResponseDTO> atualizar(
            @PathVariable Long grupoId,
            @RequestParam Long usuarioId,
            @Valid @RequestBody ConfiguracaoPalpiteRequestDTO dto) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(UsuarioNaoExisteException::new);

        ConfiguracaoPalpiteResponseDTO response =
                configuracaoPalpiteService.atualizar(
                        grupoId,
                        usuario,
                        dto
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{grupoId}/configuracao-palpite")
    public ResponseEntity<ConfiguracaoPalpiteResponseDTO> buscar(
            @PathVariable Long grupoId) {

        return ResponseEntity.ok(
                configuracaoPalpiteService.buscar(grupoId)
        );
    }
}