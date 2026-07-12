package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.dto.PalpiteAtualizacaoRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteResponseDTO;
import com.ufcg.psoft.project.service.PalpiteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grupos")
public class PalpiteController {

    private final PalpiteService palpiteService;

    public PalpiteController(PalpiteService palpiteService) {
        this.palpiteService = palpiteService;
    }

    @PostMapping("/{grupoId}/palpites")
    public ResponseEntity<PalpiteResponseDTO> criar(
            @PathVariable Long grupoId,
            @Valid @RequestBody PalpiteRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(palpiteService.criar(grupoId, dto));
    }

    @PutMapping("/palpites/{palpiteId}")
    public ResponseEntity<PalpiteResponseDTO> atualizar(
            @PathVariable Long palpiteId,
            @Valid @RequestBody PalpiteAtualizacaoRequestDTO dto) {

        return ResponseEntity.ok(
                palpiteService.atualizar(palpiteId, dto)
        );
    }

    @DeleteMapping("/palpites/{palpiteId}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long palpiteId,
            @RequestParam Long usuarioId) {

        palpiteService.excluir(palpiteId, usuarioId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{grupoId}/palpites")
    public ResponseEntity<List<PalpiteResponseDTO>> listar(
            @PathVariable Long grupoId) {

        return ResponseEntity.ok(
                palpiteService.listar(grupoId)
        );
    }

    @GetMapping("/palpites/{id}")
    public ResponseEntity<PalpiteResponseDTO> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                palpiteService.buscar(id)
        );
    }
}