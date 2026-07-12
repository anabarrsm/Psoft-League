package com.ufcg.psoft.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PalpiteRequestDTO(

        @NotNull
        Long usuarioId,

        @NotNull
        Long partidaId,

        @NotNull
        @Min(0)
        Integer golsMandante,

        @NotNull
        @Min(0)
        Integer golsVisitante

) {}