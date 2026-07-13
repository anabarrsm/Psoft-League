package com.ufcg.psoft.project.service;

import com.ufcg.psoft.project.dto.CampeonatoExternoDTO;
import com.ufcg.psoft.project.dto.FootballDataResponseDTO;
import com.ufcg.psoft.project.exception.ProjectException;
import com.ufcg.psoft.project.exception.UsuarioNaoExisteException;
import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Convite;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.CampeonatoRepository;
import com.ufcg.psoft.project.repository.ConviteRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class LigaServiceImpl implements LigaService {

    private final UsuarioRepository usuarioRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final ConviteRepository conviteRepository;
    private final GrupoBolaoRepository grupoBolaoRepository;

    @Value("${football-data.api.url:https://api.football-data.org/v4/competitions}")
    private String apiUrl;

    @Value("${football-data.api.token:mock-token}")
    private String apiToken;

    public LigaServiceImpl(
            UsuarioRepository usuarioRepository,
            CampeonatoRepository campeonatoRepository,
            ConviteRepository conviteRepository,
            GrupoBolaoRepository grupoBolaoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.campeonatoRepository = campeonatoRepository;
        this.conviteRepository = conviteRepository;
        this.grupoBolaoRepository = grupoBolaoRepository;
    }

    @Override
    @Transactional
    public void sincronizarCampeonatos(Long adminId) {
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(UsuarioNaoExisteException::new);

        if (admin.getPerfil() != Usuario.Perfil.ADMIN) {
            throw new ProjectException(
                    "Apenas o administrador do sistema pode sincronizar campeonatos."
            );
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Auth-Token", apiToken);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<FootballDataResponseDTO> resposta =
                    restTemplate.exchange(
                            apiUrl,
                            HttpMethod.GET,
                            entity,
                            FootballDataResponseDTO.class
                    );

            FootballDataResponseDTO corpo = resposta.getBody();

            if (corpo != null && corpo.competitions() != null) {
                for (CampeonatoExternoDTO dto : corpo.competitions()) {
                    if (!campeonatoRepository.existsById(dto.id())) {
                        campeonatoRepository.save(
                            Campeonato.builder()
                                .id(dto.id())
                                .nome(dto.name())
                                .urlApi(apiUrl + "/" + dto.id())
                                .ativo(false)
                                .build()
                            );
                        }
                    }
                }
        } catch (ProjectException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ProjectException(
                    "Falha na API externa: " + exception.getMessage()
            );
        }
    }

    @Override
    @Transactional
    public Campeonato alternarAtivacaoCampeonato(
            String id,
            boolean ativo,
            Long adminId) {

        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(UsuarioNaoExisteException::new);

        if (admin.getPerfil() != Usuario.Perfil.ADMIN) {
            throw new ProjectException("Acesso negado.");
        }

        Campeonato campeonato = campeonatoRepository.findById(id)
                .orElseThrow(
                        () -> new ProjectException(
                                "Campeonato nao encontrado."
                        )
                );

        campeonato.setAtivo(ativo);

        return campeonatoRepository.save(campeonato);
    }

    @Override
    @Transactional
    public GrupoBolao criarGrupo(
            GrupoBolao grupo,
            Long criadorId) {

        Usuario criador = usuarioRepository.findById(criadorId)
                .orElseThrow(UsuarioNaoExisteException::new);

        Campeonato campeonato = campeonatoRepository.findById(
                        grupo.getCampeonato().getId()
                )
                .orElseThrow(
                        () -> new ProjectException(
                                "Campeonato nao encontrado."
                        )
                );

        if (!campeonato.isAtivo()) {
            throw new ProjectException(
                    "Apenas campeonatos ativos poderao receber grupos de bolao."
            );
        }

        grupo.setCampeonato(campeonato);
        grupo.setCriador(criador);
        grupo.getParticipantes().add(criador);

        return grupoBolaoRepository.save(grupo);
    }

    @Override
    @Transactional
    public Convite convidarUsuario(
            Long grupoId,
            String emailConvidado,
            Long organizadorId) {

        GrupoBolao grupo = grupoBolaoRepository.findById(grupoId)
                .orElseThrow(
                        () -> new ProjectException(
                                "Grupo nao encontrado."
                        )
                );

        Usuario convidado = usuarioRepository.findByEmail(emailConvidado)
                .orElseThrow(UsuarioNaoExisteException::new);

        if (!grupo.getCriador().getId().equals(organizadorId)) {
            throw new ProjectException(
                    "Apenas o organizador pode enviar convites."
            );
        }

        boolean convitePendenteExiste =
                conviteRepository
                        .existsByGrupoBolaoAndUsuarioConvidadoAndStatus(
                                grupo,
                                convidado,
                                Convite.StatusConvite.PENDENTE
                        );

        if (convitePendenteExiste) {
            throw new ProjectException(
                    "Convite duplicado pendente."
            );
        }

        Convite convite = Convite.builder()
                .grupoBolao(grupo)
                .organizador(grupo.getCriador())
                .usuarioConvidado(convidado)
                .status(Convite.StatusConvite.PENDENTE)
                .build();

        System.out.println(
                "[NOTIFICACAO] Para: "
                        + convidado.getEmail()
                        + " | Voce recebeu um convite para o grupo: "
                        + grupo.getNome()
        );

        return conviteRepository.save(convite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Convite> listarConvitesPendentes(
            Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(UsuarioNaoExisteException::new);

        return conviteRepository
                .findByUsuarioConvidadoAndStatus(
                        usuario,
                        Convite.StatusConvite.PENDENTE
                );
    }

    @Override
    @Transactional
    public void entrarEmGrupoPublico(
            Long grupoId,
            Long usuarioId) {

        GrupoBolao grupo = grupoBolaoRepository.findById(grupoId)
                .orElseThrow(
                        () -> new ProjectException(
                                "Grupo nao encontrado."
                        )
                );

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(UsuarioNaoExisteException::new);

        if (grupo.getPrivacidade()
                != GrupoBolao.Privacidade.PUBLICO) {

            throw new ProjectException(
                    "O grupo nao e publico."
            );
        }

        if (grupo.getParticipantes().contains(usuario)) {
            throw new ProjectException(
                    "Usuarios ja participantes nao podem entrar novamente."
            );
        }

        grupo.adicionarParticipante(usuario);
        grupoBolaoRepository.save(grupo);
    }
}