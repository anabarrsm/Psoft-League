package com.ufcg.psoft.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CampeonatoExternoDTO(
        String id,
        String name
) {
}