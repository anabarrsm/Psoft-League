package com.ufcg.psoft.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PalpiteAtualizacaoRequestDTO(

        @NotNull
        Long usuarioId,

        @NotNull
        @Min(0)
        Integer golsMandante,

        @NotNull
        @Min(0)
        Integer golsVisitante

) {
}