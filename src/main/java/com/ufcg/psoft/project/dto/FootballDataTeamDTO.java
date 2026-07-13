package com.ufcg.psoft.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballDataTeamDTO(
        Long id,
        String name,
        String shortName,
        String tla
) {
}