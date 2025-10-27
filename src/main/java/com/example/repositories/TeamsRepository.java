package com.example.repositories;

import com.example.models.Teams;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeamsRepository extends JpaRepository<Teams, Long> {

    // ================== MÉTODOS EXISTENTES ==================

    boolean existsByNameTeams(String nameTeams); // [GPT] Usado para garantir que não haja duplicidade no POST
    boolean existsByIdTeams(Long idTeams);       // (mantido para utilidade geral)

    Optional<Teams> findByNameTeams(String nameTeams); // [GPT] Busca por nome (corrigido parâmetro para camelCase)
    Optional<Teams> findByIdTeams(Long idTeams);       // busca por ID

    // ================== MÉTODOS ADICIONADOS (GPT) ==================

    // [GPT] Usado para verificar se já existe outro time com o mesmo nome ao atualizar (PUT)
    boolean existsByNameTeamsAndIdTeamsNot(String nameTeams, Long idTeams);
}
