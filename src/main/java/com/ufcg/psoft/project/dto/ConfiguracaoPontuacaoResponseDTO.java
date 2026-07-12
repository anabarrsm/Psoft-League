package com.ufcg.psoft.project.dto;

public record ConfiguracaoPontuacaoResponseDTO(

        Long id,

        Integer pontosVencedor,

        Integer pontosEmpate,

        Integer pontosPlacarExato,

        Integer bonusRodada,

        Integer bonusMataMata

) {}