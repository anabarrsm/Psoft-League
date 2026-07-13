package com.ufcg.psoft.project.dto;

public record ConfiguracaoPalpiteResponseDTO(

        Long id,

        Long grupoId,

        Integer minutosAbertura,

        Integer minutosFechamento

) {
}