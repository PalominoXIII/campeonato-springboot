package com.example.dtos;

import jakarta.validation.constraints.NotBlank;

public record TeamsRecordDto(

        @NotBlank(message = "O nome da EQUIPE é obrigatório!")
        String nameTeams // [VALIDAÇÃO OK - campo obrigatório] // GPT
) { }

//O CHAT NÃO ALTEROU NADA, APENAS COMENTOU