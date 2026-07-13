package com.ufcg.psoft.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballDataTableEntryDTO(
        Integer position,
        FootballDataTeamDTO team,
        Integer playedGames,
        Integer won,
        Integer draw,
        Integer lost,
        Integer points,
        Integer goalsFor,
        Integer goalsAgainst,
        Integer goalDifference
) {
}