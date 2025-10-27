package com.example.controllers;

import com.example.dtos.MatchesRecordDto;
import com.example.models.Matches;
import com.example.service.MatchesService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/matches")
public class MatchesController {

    private final MatchesService matchesService;
    public MatchesController(MatchesService matchesService) {
        this.matchesService = matchesService;
    }
    // ============================= [POST] =============================
    @PostMapping
    public ResponseEntity<Matches> criarMatches(@RequestBody @Valid MatchesRecordDto matchesDto) {
        return ResponseEntity.ok(this.matchesService.salvar(matchesDto));
    }

    // ============================= [GET - LISTAR TODOS] =============================
    @GetMapping
    public ResponseEntity<List<Matches>> listarMatches() {
        return ResponseEntity.ok(this.matchesService.findAll());
    }

    // ============================= [GET - POR ID] =============================
    @GetMapping("/{id}")
    public ResponseEntity<Matches> buscarApenasUm(@PathVariable Long id) {
        Matches matches = matchesService.findById(id);
        return ResponseEntity.ok(matches);
    }

    // ============================= [PUT - ATUALIZAR] =============================
    @PutMapping("/{id}")
    public ResponseEntity<Matches> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid MatchesRecordDto dto

            ) {
        return matchesService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================= [DELETE - DELETAR] =============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        matchesService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
