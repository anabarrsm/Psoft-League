package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.service.LigaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/convites")
public class ConviteController {

    @Autowired
    private LigaService ligaService;

    @PostMapping
    public ResponseEntity<?> enviarConvite(@RequestParam String grupoId, @RequestParam String emailConvidado, @RequestParam Long organizadorId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ligaService.convidarUsuario(grupoId, emailConvidado, organizadorId));
    }

    @GetMapping("/pendentes")
    public ResponseEntity<?> listarPendentes(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(ligaService.listarConvitesPendentes(usuarioId));
    }
}