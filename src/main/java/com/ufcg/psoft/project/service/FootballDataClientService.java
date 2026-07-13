package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.FootballDataMatchesResponseDTO;
import com.ufcg.psoft.project.dto.FootballDataStandingsResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class FootballDataClientService {

    private final RestTemplate restTemplate;

    private final String baseUrl;

    private final String apiToken;

    public FootballDataClientService(
            @Value("${football-data.base-url}") String baseUrl,
            @Value("${football-data.api-token}") String apiToken) {

        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
        this.apiToken = apiToken;
    }

    public FootballDataMatchesResponseDTO buscarPartidas(
            String campeonatoId) {

        String url = baseUrl
                + "/competitions/"
                + campeonatoId
                + "/matches";

        ResponseEntity<FootballDataMatchesResponseDTO> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        criarRequisicao(),
                        FootballDataMatchesResponseDTO.class
                );

        return response.getBody();
    }

    public FootballDataStandingsResponseDTO buscarClassificacao(
            String campeonatoId) {

        String url = baseUrl
                + "/competitions/"
                + campeonatoId
                + "/standings";

        ResponseEntity<FootballDataStandingsResponseDTO> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        criarRequisicao(),
                        FootballDataStandingsResponseDTO.class
                );

        return response.getBody();
    }

    private HttpEntity<Void> criarRequisicao() {

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", apiToken);
        headers.setAccept(
                java.util.List.of(MediaType.APPLICATION_JSON)
        );

        return new HttpEntity<>(headers);
    }
}