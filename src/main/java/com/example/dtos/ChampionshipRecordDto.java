package com.example.dtos;

import jakarta.validation.constraints.*;

// DTO utilizado para validações de entrada do usuário
public record ChampionshipRecordDto(

        @NotBlank(message = "O nome do CAMPEONATO é obrigatório")
        String nameChampionship,
        @NotNull(message = "O ano do CAMPEONATO é obrigatório")
        @Positive(message = "O ano deve ser um número positivo")
        @Max(value = 3000, message = "Ano máximo permitido é 3000")
        int yearChampionship,

        @NotNull(message = "O campo startedChampionship deve ser informado (true ou false)") // GPT
        Boolean startedChampionship,

        @NotNull(message = "O campo finishedChampionship deve ser informado (true ou false)") // GPT
        Boolean finishedChampionship

) { }
