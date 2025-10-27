package com.example.service;

import com.example.dtos.ClassificationRecordDto;
import com.example.models.Classification;
import com.example.repositories.ClassificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClassificationService {

    private final ClassificationRepository repository;

    public ClassificationService(ClassificationRepository repository) {
        this.repository = repository;
    }

    // ============================= [CREATE] =============================
    @Transactional
    public Classification salvar(ClassificationRecordDto dto) {
        validarDtoBasico(dto);

        final String team = normalize(dto.team());
        final String championship = normalize(dto.championship());

        // Checa unicidade lógica
        if (repository.existsByChampionshipAndTeam(championship, team)) {
            throw new IllegalStateException("Já existe classificação para o time \"" + team +
                    "\" no campeonato \"" + championship + "\".");
        }

        // Mapeia DTO -> Entity (campos básicos)
        Classification entity = new Classification();
        entity.setTeam(team);
        entity.setChampionship(championship);

        // Contadores iniciam em 0 (snapshot inicial do time no campeonato)
        entity.setWins(0);
        entity.setDraws(0);
        entity.setLosses(0);

        // Gols (não negativos); saldo/score serão recalculados pelo Model
        entity.setGoalsScored(dto.goalsScored());
        entity.setGoalsConceded(dto.goalsConceded());

        // Persistência: @PrePersist da entidade recalcula score/saldo automaticamente
        return repository.save(entity);
    }

    // ============================= [READ] =============================
    /** Lista todas as classificações (todos os campeonatos/times). */
    public List<Classification> findAll() {
        return repository.findAll();
    }

    /** Busca uma classificação por ID (404-like se não existe). */
    public Classification findById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    /**
     * Entrega a "tabela" de um campeonato, já ordenada pelos critérios básicos:
     * 1) score (desc)  2) goalsDifference (desc)  3) goalsScored (desc)
     * Observação: critérios especiais (ex.: confronto direto) ficam no Service,
     *             se você quiser complementar depois.
     */
    public List<Classification> listarTabelaBasicaPorCampeonato(String championship) {
        final String champ = normalize(championship);
        if (isBlank(champ)) {
            throw new IllegalStateException("O NOME do CAMPEONATO é obrigatório para listar a tabela.");
        }
        return repository.findByChampionshipOrderByScoreDescGoalsDifferenceDescGoalsScoredDesc(champ);
    }

    // ============================= [UPDATE] =============================
    /**
     * Atualiza a linha (campos básicos).
     * Regras:
     * - Revalida obrigatórios e números não negativos
     * - Se mudar (championship, team), re-checa unicidade para a nova chave
     * - Score e Saldo continuam sendo recalculados automaticamente no Model
     */
    @Transactional
    public Optional<Classification> atualizar(Long id, ClassificationRecordDto dto) {
        validarDtoBasico(dto);

        final String newTeam = normalize(dto.team());
        final String newChamp = normalize(dto.championship());

        return repository.findById(id).map(existing -> {

            boolean mudouChaveLogica =
                    !newTeam.equals(existing.getTeam()) || !newChamp.equals(existing.getChampionship());

            if (mudouChaveLogica && repository.existsByChampionshipAndTeam(newChamp, newTeam)) {
                throw new IllegalStateException("Já existe classificação para o time \"" + newTeam +
                        "\" no campeonato \"" + newChamp + "\".");
            }

            // Atualiza dados básicos
            existing.setTeam(newTeam);
            existing.setChampionship(newChamp);
            existing.setGoalsScored(dto.goalsScored());
            existing.setGoalsConceded(dto.goalsConceded());

            // Persistência: @PreUpdate da entidade recalcula score/saldo automaticamente
            return repository.save(existing);
        });
    }

    // ============================= [DELETE] =============================
    /** Exclui uma classificação por ID. (Futuro: bloquear se tiver vínculos relevantes.) */
    @Transactional
    public void deletar(Long id) {
        repository.deleteById(id);
    }

    // ============================= [VALIDAÇÕES & HELPERS] =============================
    private void validarDtoBasico(ClassificationRecordDto dto) {
        if (dto == null) {
            throw new IllegalStateException("Payload obrigatório.");
        }
        if (isBlank(dto.team())) {
            throw new IllegalStateException("O NOME da equipe é obrigatório.");
        }
        if (isBlank(dto.championship())) {
            throw new IllegalStateException("O NOME do CAMPEONATO é obrigatório.");
        }
        if (dto.goalsScored() < 0) {
            throw new IllegalStateException("Os GOLS marcados não podem ser negativos.");
        }
        if (dto.goalsConceded() < 0) {
            throw new IllegalStateException("Os GOLS sofridos não podem ser negativos.");
        }
    }

    /** Normaliza strings de entrada (trim); mantém o case original para mensagens. */
    private String normalize(String s) {
        return (s == null) ? null : s.trim();
    }

    /** Checa string nula/vazia após trim. */
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
