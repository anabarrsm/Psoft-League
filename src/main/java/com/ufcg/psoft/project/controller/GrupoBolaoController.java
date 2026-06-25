package com.ufcg.psoft.project.controller;

import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.service.LigaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/grupos")
public class GrupoBolaoController {

    @Autowired
    private LigaService ligaService;

    @PostMapping
    public ResponseEntity<?> criarGrupo(@RequestBody GrupoBolao grupo, @RequestParam Long criadorId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ligaService.criarGrupo(grupo, criadorId));
    }
}