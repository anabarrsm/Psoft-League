package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.FootballDataResponseDTO;
import com.ufcg.psoft.project.dto.CampeonatoExternoDTO;
import com.ufcg.psoft.project.model.*;
import com.ufcg.psoft.project.repository.*;
import com.ufcg.psoft.project.exception.UsuarioNaoExisteException;
import com.ufcg.psoft.project.exception.ProjectException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Service
public class LigaServiceImpl implements LigaService {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private CampeonatoRepository campeonatoRepository;
    @Autowired private GrupoBolaoRepository grupoBolaoRepository;

    @Value("${football-data.api.url:https://api.football-data.org/v4/competitions}") 
    private String apiUrl;

    @Value("${football-data.api.token:mock-token}") 
    private String apiToken;

    @Override
    @Transactional
    public void sincronizarCampeonatos(Long adminId) {
        Usuario admin = usuarioRepository.findById(adminId).orElseThrow(UsuarioNaoExisteException::new);
        
        if (admin.getPerfil() != Usuario.Perfil.ADMIN) {
            throw new ProjectException("Apenas o administrador do sistema pode sincronizar campeonatos.");
        }

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Auth-Token", apiToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<FootballDataResponseDTO> resposta = restTemplate.exchange(
                    apiUrl, HttpMethod.GET, entity, FootballDataResponseDTO.class
            );

            if (resposta.getBody() != null && resposta.getBody().getCompetitions() != null) {
                for (CampeonatoExternoDTO dto : resposta.getBody().getCompetitions()) {
                    if (!campeonatoRepository.existsById(dto.getId())) {
                        campeonatoRepository.save(Campeonato.builder()
                                .id(dto.getId()).nome(dto.getName()).urlApi(apiUrl + "/" + dto.getId()).ativo(false).build());
                    }
                }
            }
        } catch (Exception e) {
            throw new ProjectException("Falha na API externa: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Campeonato alternarAtivacaoCampeonato(String id, boolean ativo, Long adminId) {
        Usuario admin = usuarioRepository.findById(adminId).orElseThrow(UsuarioNaoExisteException::new);
        if (admin.getPerfil() != Usuario.Perfil.ADMIN) {
            throw new ProjectException("Acesso negado.");
        }
        Campeonato camp = campeonatoRepository.findById(id).orElseThrow(() -> new ProjectException("Campeonato nao encontrado"));
        camp.setAtivo(ativo);
        return campeonatoRepository.save(camp);
    }

    @Override
    @Transactional
    public GrupoBolao criarGrupo(GrupoBolao grupo, Long criadorId) {
        Usuario criador = usuarioRepository.findById(criadorId).orElseThrow(UsuarioNaoExisteException::new);
        Campeonato camp = campeonatoRepository.findById(grupo.getCampeonato().getId())
                .orElseThrow(() -> new ProjectException("Campeonato nao encontrado"));

        if (!camp.isAtivo()) {
            throw new ProjectException("Apenas campeonatos ativos poderao receber grupos de bolao.");
        }

        grupo.setCriador(criador);
        grupo.getParticipantes().add(criador);
        return grupoBolaoRepository.save(grupo);
    }

}