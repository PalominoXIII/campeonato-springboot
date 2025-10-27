package com.example.repositories;

import com.example.models.Championship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChampionshipRepository extends JpaRepository<Championship, Long> {

    boolean existsByNameChampionship(String nameChampionship);

    Optional<Championship> findByNameChampionship(String nameChampionship);


    boolean existsByNameChampionshipAndYearChampionship(String nameChampionship, int yearChampionship); // GPT

    // ====================== [ALTERAÇÃO PARA ATUALIZAÇÃO - GPT] ======================
    // Esta regra permite verificar duplicidade ao atualizar, ignorando o próprio ID.
    // Isso garante que você possa alterar um championship sem ser bloqueado por ele mesmo.
    boolean existsByNameChampionshipAndYearChampionshipAndIdChampionshipNot(
            String nameChampionship,
            int yearChampionship,
            Long idChampionship
    );
}