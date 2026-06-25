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
    @Autowired private ConviteRepository conviteRepository;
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

    @Override
    @Transactional
    public Convite convidarUsuario(String grupoId, String emailConvidado, Long organizadorId) {
        GrupoBolao grupo = grupoBolaoRepository.findById(grupoId).orElseThrow(() -> new ProjectException("Grupo nao encontrado"));
        Usuario convidado = usuarioRepository.findByEmail(emailConvidado).orElseThrow(UsuarioNaoExisteException::new);

        if (!grupo.getCriador().getId().equals(organizadorId)) {
            throw new ProjectException("Apenas o organizador pode enviar convites.");
        }
        if (conviteRepository.existsByGrupoBolaoAndUsuarioConvidadoAndStatus(grupo, convidado, Convite.StatusConvite.PENDENTE)) {
            throw new ProjectException("Convite duplicado pendente.");
        }

        Convite convite = Convite.builder()
                .grupoBolao(grupo)
                .organizador(grupo.getCriador())
                .usuarioConvidado(convidado)
                .status(Convite.StatusConvite.PENDENTE)
                .build();

        System.out.println("[NOTIFICAÇÃO] Para: " + convidado.getEmail() + " | Voce recebeu um convite para o grupo: " + grupo.getNome());
        return conviteRepository.save(convite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Convite> listarConvitesPendentes(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(UsuarioNaoExisteException::new);
        return conviteRepository.findByUsuarioConvidadoAndStatus(usuario, Convite.StatusConvite.PENDENTE);
    }

    @Override
    @Transactional
    public void entrarEmGrupoPublico(String grupoId, Long usuarioId) {
        GrupoBolao grupo = grupoBolaoRepository.findById(grupoId).orElseThrow(() -> new ProjectException("Grupo nao encontrado"));
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(UsuarioNaoExisteException::new);

        if (grupo.getPrivacidade() != GrupoBolao.Privacidade.PUBLICO) {
            throw new ProjectException("O grupo nao e publico.");
        }
        if (grupo.getParticipantes().contains(usuario)) {
            throw new ProjectException("Usuarios ja participantes nao podem entrar novamente.");
        }

        grupo.adicionarParticipante(usuario);
        grupoBolaoRepository.save(grupo);
    }

}