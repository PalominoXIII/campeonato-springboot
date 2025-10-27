package com.example.controllers;

import com.example.dtos.ClassificationRecordDto;
import com.example.models.Classification;
import com.example.service.ClassificationService; // GPT: injeta a SERVICE (regra de negócio)
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;                     // GPT: para retornar 201/409 etc.
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classification")
public class ClassificationController {
    private final ClassificationService classificationService;

    public ClassificationController(ClassificationService classificationService) {
        this.classificationService = classificationService;
    }

    // ============================= [POST - CRIAR] =============================
    @PostMapping
    public ResponseEntity<?> criarClassification(
            @RequestBody @Valid ClassificationRecordDto classificationRecordDto
    ) {
        try {
            Classification saved = this.classificationService.salvar(classificationRecordDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // ============================= [GET - LISTAR TODOS] =============================
    @GetMapping
    public ResponseEntity<List<Classification>> listarClassification() {
        return ResponseEntity.ok(this.classificationService.findAll());
    }

    // ============================= [GET - POR ID] =============================
    @GetMapping("/{id}")
    public ResponseEntity<Classification> buscarApenasUm(@PathVariable Long id) {
        Classification classification = classificationService.findById(id);
        return ResponseEntity.ok(classification);
    }

    // ============================= [GET - TABELA POR CAMPEONATO] =============================
    @GetMapping("/table")
    public ResponseEntity<?> listarTabelaPorCampeonato(@RequestParam String championship) {
        try {
            List<Classification> tabela = classificationService.listarTabelaBasicaPorCampeonato(championship); // GPT
            return ResponseEntity.ok(tabela);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // ============================= [PUT - ATUALIZAR] =============================
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ClassificationRecordDto dto
    ) {
        try {
            return classificationService.atualizar(id, dto) // GPT
                    .map(ResponseEntity::ok)                // GPT
                    .orElse(ResponseEntity.notFound().build()); // GPT
        } catch (IllegalStateException e) { // GPT: ex.: duplicidade (championship, team)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage()); // GPT
        }
    }

    // ============================= [DELETE - DELETAR] =============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        classificationService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
