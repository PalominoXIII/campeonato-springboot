package com.example.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ClassificationRecordDto(
        @NotBlank(message = "O NOME da equipe é obrigatório.")
        String team,

        @NotBlank(message = "O NOME do CAMPEONATO é obrigatório.")
        String championship,

        @Min(value = 0, message = "A PONTUAÇÃO não pode ser negativa.")
        int score,

        @Min(value = 0, message = "Os GOLS pontuados não podem ser negativos")
        int goalsScored,

        @Min(value = 0, message = "Os GOLS recebidos não podem ser negativos.")
        int goalsConceded,

        @Min(value = 0, message = "Os GOLS do time mandante não podem ser negativos.")
        int goalsDifference
) {

}
