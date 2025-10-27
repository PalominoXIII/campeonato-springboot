package com.example.controllers;

import com.example.dtos.ChampionshipRecordDto;
import com.example.models.Championship;
import com.example.service.ChampionshipService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/championship")
public class ChampionshipController {

    private final ChampionshipService championshipService;

    public ChampionshipController(ChampionshipService championshipService) {
        this.championshipService = championshipService;
    }

    // ============================= [POST] =============================
    @PostMapping
    public ResponseEntity<Championship> criarChampionship(@RequestBody @Valid ChampionshipRecordDto championshipDto) {
        return ResponseEntity.ok(this.championshipService.salvar(championshipDto));
    }

    // ============================= [GET - LISTAR TODOS] =============================
    @GetMapping
    public ResponseEntity<List<Championship>> listarChampionships() {
        return ResponseEntity.ok(championshipService.findAll());
    }

    // ============================= [GET - POR ID] =============================
    @GetMapping("/{id}")
    public ResponseEntity<Championship> buscarApenasUm(@PathVariable Long id) {
        Championship championship = championshipService.findById(id);
        return ResponseEntity.ok(championship);
    }

    // ============================= [PUT - ATUALIZAR] =============================
    @PutMapping("/{id}")
    public ResponseEntity<Championship> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ChampionshipRecordDto dto
    ) {
        return championshipService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================= [DELETE - DELETAR] =============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        championshipService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
