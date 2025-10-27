package com.example.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

// [ALTERAÇÃO - GPT] DTO focado apenas em validações de ENTRADA (formato/obrigatoriedade).
//                   Regras de negócio (ex.: +3 dias, A ≠ B, agenda, ida/volta) ficarão no Service.
public record MatchesRecordDto(

        @NotBlank(message = "O nome do TIME LOCAL é obrigatório.") // [ALTERAÇÃO - GPT] Obrigatório
        String homeTeam,

        @NotBlank(message = "O nome do TIME VISITANTE é obrigatório.") // [ALTERAÇÃO - GPT] Obrigatório
        String visitingTeam,

        // [ALTERAÇÃO - GPT] Opcional para permitir AMISTOSOS (sem campeonato).
        //                    Se vier null/vazio, a Service interpretará como amistoso.
        String championship,

        @NotNull(message = "A DATA da partida é obrigatória.") // [ALTERAÇÃO - GPT] Usar LocalDate para viabilizar validações de calendário no Service
        LocalDate matchDate,

        // [ALTERAÇÃO - GPT] Gols não negativos; para jogos futuros, a Service pode normalizar para 0.
        @Min(value = 0, message = "Os GOLS do time mandante não podem ser negativos.")
        int homeTeamGoals,

        @Min(value = 0, message = "Os GOLS do time visitante não podem ser negativos.")
        int visitingTeamGoals

        // [ALTERAÇÃO - GPT] Removidos do DTO: startedMatch e finishedMatch.
        //                   Estados serão controlados via Service/endpoints específicos (start/score/finish).
) {}
