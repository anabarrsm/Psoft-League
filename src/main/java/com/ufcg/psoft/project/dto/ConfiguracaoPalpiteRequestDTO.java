package com.ufcg.psoft.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ConfiguracaoPalpiteRequestDTO(

        @NotNull
        @Min(1)
        Integer minutosAbertura,

        @NotNull
        @Min(0)
        Integer minutosFechamento

) {
}