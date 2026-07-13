package com.ufcg.psoft.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballDataStandingDTO(
        String stage,
        String type,
        List<FootballDataTableEntryDTO> table
) {
}