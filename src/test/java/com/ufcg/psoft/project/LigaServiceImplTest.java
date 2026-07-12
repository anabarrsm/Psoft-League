package com.ufcg.psoft.project;

import com.ufcg.psoft.project.exception.ProjectException;
import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Convite;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.CampeonatoRepository;
import com.ufcg.psoft.project.repository.ConviteRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import com.ufcg.psoft.project.service.LigaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes de Regras da Liga (US1, US3, US4, US5)")
class LigaServiceImplTest {

    @InjectMocks
    private LigaServiceImpl ligaService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private GrupoBolaoRepository grupoBolaoRepository;

    @Mock
    private ConviteRepository conviteRepository;

    private Usuario admin;
    private Usuario usuarioComum;
    private Usuario convidado;
    private Campeonato campeonatoAtivo;
    private Campeonato campeonatoInativo;
    private GrupoBolao grupoPublico;
    private GrupoBolao grupoPrivado;

    @BeforeEach
    void setUp() {
        admin = Usuario.builder()
                .id(1L)
                .nome("Admin")
                .perfil(Usuario.Perfil.ADMIN)
                .build();

        usuarioComum = Usuario.builder()
                .id(2L)
                .nome("User Comum")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        convidado = Usuario.builder()
                .id(3L)
                .nome("Convidado")
                .email("convidado@psoft.com")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        campeonatoAtivo = Campeonato.builder()
                .id("BSA")
                .nome("Brasileirao Serie A")
                .ativo(true)
                .build();

        campeonatoInativo = Campeonato.builder()
                .id("CL")
                .nome("Champions League")
                .ativo(false)
                .build();

        grupoPublico = GrupoBolao.builder()
                .id(1L)
                .nome("Bolao Publico")
                .campeonato(campeonatoAtivo)
                .criador(usuarioComum)
                .privacidade(GrupoBolao.Privacidade.PUBLICO)
                .limiteParticipantes(5)
                .build();

        grupoPrivado = GrupoBolao.builder()
                .id(2L)
                .nome("Bolao Privado")
                .campeonato(campeonatoAtivo)
                .criador(usuarioComum)
                .privacidade(GrupoBolao.Privacidade.PRIVADO)
                .limiteParticipantes(5)
                .build();
    }

    @Test
    @DisplayName("US1 - Admin pode ativar ou desativar um campeonato com sucesso")
    void testAdminAlteraStatusCampeonato() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(admin));

        when(campeonatoRepository.findById("CL"))
                .thenReturn(Optional.of(campeonatoInativo));

        when(campeonatoRepository.save(any(Campeonato.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Campeonato resultado =
                ligaService.alternarAtivacaoCampeonato("CL", true, 1L);

        assertTrue(resultado.isAtivo());
    }

    @Test
    @DisplayName("US1 - Usuário comum não pode mudar o status de um campeonato")
    void testUsuarioComumNaoPodeMudarStatusCampeonato() {
        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuarioComum));

        assertThrows(
                ProjectException.class,
                () -> ligaService.alternarAtivacaoCampeonato(
                        "BSA",
                        false,
                        2L
                )
        );
    }

    @Test
    @DisplayName("US1 - Sincronização falha se o usuário não for administrador")
    void testSincronizarCampeonatosSemSerAdminLancaExcecao() {
        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuarioComum));

        assertThrows(
                ProjectException.class,
                () -> ligaService.sincronizarCampeonatos(2L)
        );
    }

    @Test
    @DisplayName("US3 - Deve criar grupo com sucesso se o campeonato estiver ativo")
    void testCriarGrupoComCampeonatoAtivo() {
        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuarioComum));

        when(campeonatoRepository.findById("BSA"))
                .thenReturn(Optional.of(campeonatoAtivo));

        when(grupoBolaoRepository.save(any(GrupoBolao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        GrupoBolao resultado =
                ligaService.criarGrupo(grupoPublico, 2L);

        assertNotNull(resultado);
        assertEquals(usuarioComum, resultado.getCriador());
        assertTrue(resultado.getParticipantes().contains(usuarioComum));
    }

    @Test
    @DisplayName("US3 - Deve impedir criação de grupo para campeonato inativo")
    void testCriarGrupoComCampeonatoInativoLancaExcecao() {
        grupoPublico.setCampeonato(campeonatoInativo);

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuarioComum));

        when(campeonatoRepository.findById("CL"))
                .thenReturn(Optional.of(campeonatoInativo));

        ProjectException exception = assertThrows(
                ProjectException.class,
                () -> ligaService.criarGrupo(grupoPublico, 2L)
        );

        assertEquals(
                "Apenas campeonatos ativos poderao receber grupos de bolao.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("US4 - Organizador pode enviar convite para grupo privado")
    void testOrganizadorEnviaConviteComSucesso() {
        when(grupoBolaoRepository.findById(2L))
                .thenReturn(Optional.of(grupoPrivado));

        when(usuarioRepository.findByEmail("convidado@psoft.com"))
                .thenReturn(Optional.of(convidado));

        when(conviteRepository
                .existsByGrupoBolaoAndUsuarioConvidadoAndStatus(
                        any(),
                        any(),
                        any()
                ))
                .thenReturn(false);

        when(conviteRepository.save(any(Convite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Convite resultado =
                ligaService.convidarUsuario(
                        2L,
                        "convidado@psoft.com",
                        2L
                );

        assertNotNull(resultado);
        assertEquals(
                Convite.StatusConvite.PENDENTE,
                resultado.getStatus()
        );
    }

    @Test
    @DisplayName("US4 - Usuário que não é organizador não pode enviar convite")
    void testNaoOrganizadorTentaConvidarLancaExcecao() {
        when(grupoBolaoRepository.findById(2L))
                .thenReturn(Optional.of(grupoPrivado));

        when(usuarioRepository.findByEmail("convidado@psoft.com"))
                .thenReturn(Optional.of(convidado));

        assertThrows(
                ProjectException.class,
                () -> ligaService.convidarUsuario(
                        2L,
                        "convidado@psoft.com",
                        3L
                )
        );
    }

    @Test
    @DisplayName("US4 - Não permite convite duplicado pendente")
    void testEnviarConviteDuplicadoLancaExcecao() {
        when(grupoBolaoRepository.findById(2L))
                .thenReturn(Optional.of(grupoPrivado));

        when(usuarioRepository.findByEmail("convidado@psoft.com"))
                .thenReturn(Optional.of(convidado));

        when(conviteRepository
                .existsByGrupoBolaoAndUsuarioConvidadoAndStatus(
                        any(),
                        any(),
                        eq(Convite.StatusConvite.PENDENTE)
                ))
                .thenReturn(true);

        assertThrows(
                ProjectException.class,
                () -> ligaService.convidarUsuario(
                        2L,
                        "convidado@psoft.com",
                        2L
                )
        );
    }

    @Test
    @DisplayName("US5 - Permite entrada em grupo público")
    void testEntrarEmGrupoPublicoComSucesso() {
        when(grupoBolaoRepository.findById(1L))
                .thenReturn(Optional.of(grupoPublico));

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(convidado));

        assertDoesNotThrow(
                () -> ligaService.entrarEmGrupoPublico(1L, 3L)
        );

        assertTrue(
                grupoPublico.getParticipantes().contains(convidado)
        );
    }

    @Test
    @DisplayName("US5 - Não permite entrada direta em grupo privado")
    void testEntrarDiretamenteEmGrupoPrivadoLancaExcecao() {
        when(grupoBolaoRepository.findById(2L))
                .thenReturn(Optional.of(grupoPrivado));

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(convidado));

        ProjectException exception = assertThrows(
                ProjectException.class,
                () -> ligaService.entrarEmGrupoPublico(2L, 3L)
        );

        assertEquals(
                "O grupo nao e publico.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("US5 - Impede entrada duplicada no grupo")
    void testEntrarEmGrupoOndeJaEParticipanteLancaExcecao() {
        grupoPublico.getParticipantes().add(convidado);

        when(grupoBolaoRepository.findById(1L))
                .thenReturn(Optional.of(grupoPublico));

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(convidado));

        assertThrows(
                ProjectException.class,
                () -> ligaService.entrarEmGrupoPublico(1L, 3L)
        );
    }
}