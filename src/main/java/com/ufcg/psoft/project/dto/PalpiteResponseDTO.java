package com.ufcg.psoft.project.dto;

public record PalpiteResponseDTO(

        Long id,

        Long usuarioId,

        Long grupoId,

        Long partidaId,

        Integer golsMandante,

        Integer golsVisitante

) {}