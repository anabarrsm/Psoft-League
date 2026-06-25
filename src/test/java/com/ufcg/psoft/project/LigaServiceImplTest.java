package com.ufcg.psoft.project;

import com.ufcg.psoft.project.exception.ProjectException;
import com.ufcg.psoft.project.exception.UsuarioNaoExisteException;
import com.ufcg.psoft.project.model.*;
import com.ufcg.psoft.project.repository.*;
import com.ufcg.psoft.project.service.LigaServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@DisplayName("Testes de Integração e Regras da Liga (US1, US3, US4, US5)")
class LigaServiceImplTest {

    @InjectMocks
    private LigaServiceImpl ligaService;

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private GrupoBolaoRepository grupoBolaoRepository;
    @Mock private ConviteRepository conviteRepository;

    private Usuario admin;
    private Usuario usuarioComum;
    private Usuario convidado;
    private Campeonato campeonatoAtivo;
    private Campeonato campeonatoInativo;
    private GrupoBolao grupoPublico;
    private GrupoBolao grupoPrivado;

    @BeforeEach
    void setUp() {
        admin = Usuario.builder().id(1L).nome("Admin").perfil(Usuario.Perfil.ADMIN).build();
        usuarioComum = Usuario.builder().id(2L).nome("User Comum").perfil(Usuario.Perfil.PADRAO).build();
        convidado = Usuario.builder().id(3L).nome("Convidado").email("convidado@psoft.com").perfil(Usuario.Perfil.PADRAO).build();

        campeonatoAtivo = Campeonato.builder().id("BSA").nome("Brasileirao Seria A").ativo(true).build();
        campeonatoInativo = Campeonato.builder().id("CL").nome("Champions League").ativo(false).build();

        grupoPublico = GrupoBolao.builder()
                .id("grupo-pub")
                .nome("Bolao Publico")
                .campeonato(campeonatoAtivo)
                .criador(usuarioComum)
                .privacidade(GrupoBolao.Privacidade.PUBLICO)
                .limiteParticipantes(5)
                .build();

        grupoPrivado = GrupoBolao.builder()
                .id("grupo-priv")
                .nome("Bolao Privado")
                .campeonato(campeonatoAtivo)
                .criador(usuarioComum)
                .privacidade(GrupoBolao.Privacidade.PRIVADO)
                .limiteParticipantes(5)
                .build();
    }

    // testes us1

    @Test
    @DisplayName("US1 - Admin pode ativar ou desativar um campeonato com sucesso")
    void testAdminAlteraStatusCampeonato() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(campeonatoRepository.findById("CL")).thenReturn(Optional.of(campeonatoInativo));
        when(campeonatoRepository.save(any(Campeonato.class))).thenAnswer(i -> i.getArguments()[0]);

        Campeonato resultado = ligaService.alternarAtivacaoCampeonato("CL", true, 1L);

        assertTrue(resultado.isAtivo());
    }

    @Test
    @DisplayName("US1 - Usuário comum NÃO pode mudar o status de um campeonato")
    void testUsuarioComumNaoPodeMudarStatusCampeonato() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioComum));

        assertThrows(ProjectException.class, () -> 
            ligaService.alternarAtivacaoCampeonato("BSA", false, 2L)
        );
    }

    @Test
    @DisplayName("US1 - Sincronização falha se o ID fornecido não for de um Admin")
    void testSincronizarCampeonatosSemSerAdminLancaExcecao() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioComum));

        assertThrows(ProjectException.class, () -> ligaService.sincronizarCampeonatos(2L));
    }

    // testes us3

    @Test
    @DisplayName("US3 - Deve criar grupo de bolão com sucesso se o campeonato estiver ativo")
    void testCriarGrupoComCampeonatoAtivo() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioComum));
        when(campeonatoRepository.findById("BSA")).thenReturn(Optional.of(campeonatoAtivo));
        when(grupoBolaoRepository.save(any(GrupoBolao.class))).thenAnswer(i -> i.getArguments()[0]);

        GrupoBolao resultado = ligaService.criarGrupo(grupoPublico, 2L);

        assertNotNull(resultado);
        assertEquals(usuarioComum, resultado.getCriador());
        assertTrue(resultado.getParticipantes().contains(usuarioComum));
    }

    @Test
    @DisplayName("US3 - Deve barrar a criação de grupo se o campeonato estiver inativo")
    void testCriarGrupoComCampeonatoInativoLancaExcecao() {
        grupoPublico.setCampeonato(campeonatoInativo);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioComum));
        when(campeonatoRepository.findById("CL")).thenReturn(Optional.of(campeonatoInativo));

        ProjectException exception = assertThrows(ProjectException.class, () -> 
            ligaService.criarGrupo(grupoPublico, 2L)
        );

        assertEquals("Apenas campeonatos ativos poderao receber grupos de bolao.", exception.getMessage());
    }

    // testes us4

    @Test
    @DisplayName("US4 - Organizador pode enviar convite para grupo privado")
    void testOrganizadorEnviaConviteComSucesso() {
        when(grupoBolaoRepository.findById("grupo-priv")).thenReturn(Optional.of(grupoPrivado));
        when(usuarioRepository.findByEmail("convidado@psoft.com")).thenReturn(Optional.of(convidado));
        when(conviteRepository.existsByGrupoBolaoAndUsuarioConvidadoAndStatus(any(), any(), any())).thenReturn(false);
        when(conviteRepository.save(any(Convite.class))).thenAnswer(i -> i.getArguments()[0]);

        Convite resultado = ligaService.convidarUsuario("grupo-priv", "convidado@psoft.com", 2L);

        assertNotNull(resultado);
        assertEquals(Convite.StatusConvite.PENDENTE, resultado.getStatus());
    }

    @Test
    @DisplayName("US4 - Usuário que NÃO é o criador/organizador não pode enviar convites")
    void testNaoOrganizadorTentaConvidarLancaExcecao() {
        when(grupoBolaoRepository.findById("grupo-priv")).thenReturn(Optional.of(grupoPrivado));
        when(usuarioRepository.findByEmail("convidado@psoft.com")).thenReturn(Optional.of(convidado));

        assertThrows(ProjectException.class, () -> 
            ligaService.convidarUsuario("grupo-priv", "convidado@psoft.com", 3L) // id do convidado tentando convidar
        );
    }

    @Test
    @DisplayName("US4 - Não permite disparo de convites duplicados que ainda estejam Pendentes")
    void testEnviarConviteDuplicadoLancaExcecao() {
        when(grupoBolaoRepository.findById("grupo-priv")).thenReturn(Optional.of(grupoPrivado));
        when(usuarioRepository.findByEmail("convidado@psoft.com")).thenReturn(Optional.of(convidado));
        when(conviteRepository.existsByGrupoBolaoAndUsuarioConvidadoAndStatus(any(), any(), eq(Convite.StatusConvite.PENDENTE))).thenReturn(true);

        assertThrows(ProjectException.class, () -> 
            ligaService.convidarUsuario("grupo-priv", "convidado@psoft.com", 2L)
        );
    }

    // testes us5

    @Test
    @DisplayName("US5 - Permite entrada direta em um grupo público")
    void testEntrarEmGrupoPublicoComSucesso() {
        when(grupoBolaoRepository.findById("grupo-pub")).thenReturn(Optional.of(grupoPublico));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(convidado));

        assertDoesNotThrow(() -> ligaService.entrarEmGrupoPublico("grupo-pub", 3L));
        assertTrue(grupoPublico.getParticipantes().contains(convidado));
    }

    @Test
    @DisplayName("US5 - Lança exceção se usuário tentar entrar diretamente em um grupo Privado")
    void testEntrarDiretamenteEmGrupoPrivadoLancaExcecao() {
        when(grupoBolaoRepository.findById("grupo-priv")).thenReturn(Optional.of(grupoPrivado));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(convidado));

        ProjectException exception = assertThrows(ProjectException.class, () -> 
            ligaService.entrarEmGrupoPublico("grupo-priv", 3L)
        );

        assertEquals("O grupo nao e publico.", exception.getMessage());
    }

    @Test
    @DisplayName("US5 - Impede que um usuário entre em um grupo em que ele já participa")
    void testEntrarEmGrupoOndeJaEParticipanteLancaExcecao() {
        grupoPublico.getParticipantes().add(convidado); // Adiciona previamente
        when(grupoBolaoRepository.findById("grupo-pub")).thenReturn(Optional.of(grupoPublico));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(convidado));

        assertThrows(ProjectException.class, () -> 
            ligaService.entrarEmGrupoPublico("grupo-pub", 3L)
        );
    }
}