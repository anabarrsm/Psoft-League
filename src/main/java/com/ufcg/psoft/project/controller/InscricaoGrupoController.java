package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.service.LigaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/grupos/publicos")
public class InscricaoGrupoController {

    @Autowired
    private LigaService ligaService;

    @PostMapping("/{grupoId}/entrar")
    public ResponseEntity<?> entrarNoGrupo(@PathVariable String grupoId, @RequestParam Long usuarioId) {
        ligaService.entrarEmGrupoPublico(grupoId, usuarioId);
        return ResponseEntity.ok("Inscricao realizada com sucesso!");
    }
}