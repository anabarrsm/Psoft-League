package com.ufcg.psoft.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ConfiguracaoPontuacaoRequestDTO(

        @NotNull
        Long organizadorId,

        @NotNull
        @Min(0)
        Integer pontosVencedor,

        @NotNull
        @Min(0)
        Integer pontosEmpate,

        @NotNull
        @Min(0)
        Integer pontosPlacarExato,

        @NotNull
        @Min(0)
        Integer bonusRodada,

        @NotNull
        @Min(0)
        Integer bonusMataMata

) {}