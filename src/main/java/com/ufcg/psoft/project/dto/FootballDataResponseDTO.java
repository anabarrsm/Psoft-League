package com.ufcg.psoft.project.dto;

import lombok.Data;
import java.util.List;

@Data
public class FootballDataResponseDTO {
    private List<CampeonatoExternoDTO> competitions;
}