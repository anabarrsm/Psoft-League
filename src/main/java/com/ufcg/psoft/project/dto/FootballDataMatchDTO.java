package com.ufcg.psoft.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballDataMatchDTO(
        Long id,
        String utcDate,
        String status,
        Integer matchday,
        String stage,
        FootballDataTeamDTO homeTeam,
        FootballDataTeamDTO awayTeam,
        FootballDataScoreDTO score
) {
}