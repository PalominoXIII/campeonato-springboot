package com.example.repositories;

import com.example.models.Matches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // [ALTERAÇÃO - GPT]
import org.springframework.data.repository.query.Param; // [ALTERAÇÃO - GPT]
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MatchesRepository extends JpaRepository<Matches, Long> {

    // [ALTERAÇÃO - GPT] Evitar duplicidade exata (mesmo par, mesma data, mesmo "contexto" de campeonato)
    @Query("""
           SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
           FROM Matches m
           WHERE ((:championship IS NULL AND m.championship IS NULL) OR LOWER(m.championship) = LOWER(:championship))
             AND LOWER(m.homeTeam) = LOWER(:home)
             AND LOWER(m.visitingTeam) = LOWER(:visit)
             AND m.matchDate = :date
           """)
    boolean existsExactMatch(@Param("championship") String championship,
                             @Param("home") String home,
                             @Param("visit") String visit,
                             @Param("date") LocalDate date);

    // [ALTERAÇÃO - GPT] Buscar todos os confrontos entre dois times (ida/volta) dentro do mesmo campeonato (ou amistoso, se null)
    @Query("""
           SELECT m
           FROM Matches m
           WHERE ((LOWER(m.homeTeam) = LOWER(:teamA) AND LOWER(m.visitingTeam) = LOWER(:teamB))
               OR (LOWER(m.homeTeam) = LOWER(:teamB) AND LOWER(m.visitingTeam) = LOWER(:teamA)))
             AND ((:championship IS NULL AND m.championship IS NULL) OR LOWER(m.championship) = LOWER(:championship))
           ORDER BY m.matchDate ASC
           """)
    List<Matches> findHeadToHead(@Param("teamA") String teamA,
                                 @Param("teamB") String teamB,
                                 @Param("championship") String championship);

    // [ALTERAÇÃO - GPT] Buscar jogos de um time numa janela (para proibir mesmo dia e dias consecutivos)
    @Query("""
           SELECT m
           FROM Matches m
           WHERE (LOWER(m.homeTeam) = LOWER(:team) OR LOWER(m.visitingTeam) = LOWER(:team))
             AND m.matchDate BETWEEN :start AND :end
           """)
    List<Matches> findTeamMatchesInRange(@Param("team") String team,
                                         @Param("start") LocalDate start,
                                         @Param("end") LocalDate end);
}
