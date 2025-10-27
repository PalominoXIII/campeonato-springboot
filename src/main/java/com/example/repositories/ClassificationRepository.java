package com.example.repositories;

import com.example.models.Classification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassificationRepository extends JpaRepository<Classification, Long> {

    boolean existsByChampionshipAndTeam(String championship, String team);
    Optional<Classification> findByChampionshipAndTeam(String championship, String team);
    // Métodos para recuperar a "tabela" de um campeonato inteiro.
    List<Classification> findByChampionship(String championship);
    List<Classification> findByChampionshipOrderByScoreDescGoalsDifferenceDescGoalsScoredDesc(String championship);
    long countByChampionship(String championship);
}
