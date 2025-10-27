//IMPORTS
package com.example.controllers;
import com.example.dtos.TeamsRecordDto;
import com.example.models.Teams;
import com.example.service.TeamsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

//ROTA: http://localhost:8080/teams

//LÓGICA
@RestController
@RequestMapping("/teams")
public class TeamsController {

    private final TeamsService teamsService;

    public TeamsController(TeamsService teamsService) {
        this.teamsService = teamsService;
    }

    // ============================= [POST] =============================
    @PostMapping
    public ResponseEntity<Teams> criarTeams(@RequestBody @Valid TeamsRecordDto teamsDto) {
        return ResponseEntity.ok(this.teamsService.salvar(teamsDto));
    }

    // ============================= [GET - LISTAR TODOS] =============================
    @GetMapping
    public ResponseEntity<List<Teams>> listarTeams() {
        return ResponseEntity.ok(teamsService.findAll());
    }

    // ============================= [GET - POR ID] =============================
    @GetMapping("/{id}")
    public ResponseEntity<Teams> buscarApenasUm(@PathVariable Long id) {
        Teams teams = teamsService.findById(id);
        return ResponseEntity.ok(teams);
    }

    // ============================= [PUT - ATUALIZAR] =============================
    @PutMapping("/{id}")
    public ResponseEntity<Teams> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid TeamsRecordDto dto
    ) {
        return teamsService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================= [DELETE - DELETAR] =============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        teamsService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
