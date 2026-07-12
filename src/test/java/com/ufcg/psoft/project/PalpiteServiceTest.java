package com.ufcg.psoft.project;

import com.ufcg.psoft.project.dto.PalpiteRequestDTO;
import com.ufcg.psoft.project.dto.PalpiteResponseDTO;
import com.ufcg.psoft.project.exception.GrupoNaoEncontradoException;
import com.ufcg.psoft.project.exception.PalpiteJaExisteException;
import com.ufcg.psoft.project.exception.PalpiteNaoEncontradoException;
import com.ufcg.psoft.project.exception.PartidaInvalidaException;
import com.ufcg.psoft.project.exception.PartidaNaoEncontradaException;
import com.ufcg.psoft.project.exception.UsuarioNaoExisteException;
import com.ufcg.psoft.project.exception.UsuarioNaoParticipaGrupoException;
import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Palpite;
import com.ufcg.psoft.project.model.Partida;
import com.ufcg.psoft.project.model.StatusPartida;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import com.ufcg.psoft.project.repository.PalpiteRepository;
import com.ufcg.psoft.project.repository.PartidaRepository;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import com.ufcg.psoft.project.service.PalpiteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do serviço de palpites - US7")
class PalpiteServiceTest {

    @Mock
    private PalpiteRepository palpiteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private GrupoBolaoRepository grupoRepository;

    @Mock
    private PartidaRepository partidaRepository;

    @InjectMocks
    private PalpiteService palpiteService;

    private Usuario usuario;
    private Campeonato campeonato;
    private Campeonato outroCampeonato;
    private GrupoBolao grupo;
    private Partida partida;
    private PalpiteRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L)
                .nome("Ana")
                .endereco("Campina Grande")
                .codigo("123456")
                .email("ana@email.com")
                .username("ana")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        campeonato = Campeonato.builder()
                .id("BSA")
                .nome("Brasileirao")
                .ativo(true)
                .build();

        outroCampeonato = Campeonato.builder()
                .id("CL")
                .nome("Champions League")
                .ativo(true)
                .build();

        grupo = GrupoBolao.builder()
                .id(1L)
                .nome("Bolao UFCG")
                .descricao("Grupo publico")
                .campeonato(campeonato)
                .criador(usuario)
                .privacidade(GrupoBolao.Privacidade.PUBLICO)
                .limiteParticipantes(10)
                .build();

        grupo.getParticipantes().add(usuario);

        partida = Partida.builder()
                .idApi(100L)
                .timeMandante("Time A")
                .timeVisitante("Time B")
                .dataHora(LocalDateTime.now().plusDays(1))
                .status(StatusPartida.AGENDADA)
                .campeonato(campeonato)
                .build();

        requestDTO = new PalpiteRequestDTO(
                1L,
                100L,
                2,
                1
        );
    }

    @Test
    @DisplayName("Deve criar palpite quando todas as regras forem atendidas")
    void deveCriarPalpite() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.of(partida));

        when(palpiteRepository.existsByUsuarioAndGrupoAndPartida(
                usuario,
                grupo,
                partida
        )).thenReturn(false);

        when(palpiteRepository.save(any(Palpite.class)))
                .thenAnswer(invocation -> {
                    Palpite palpite = invocation.getArgument(0);
                    ReflectionTestUtils.setField(palpite, "id", 10L);
                    return palpite;
                });

        PalpiteResponseDTO response =
                palpiteService.criar(1L, requestDTO);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(1L, response.usuarioId());
        assertEquals(1L, response.grupoId());
        assertEquals(100L, response.partidaId());
        assertEquals(2, response.golsMandante());
        assertEquals(1, response.golsVisitante());

        verify(palpiteRepository).save(any(Palpite.class));
    }

    @Test
    @DisplayName("Deve salvar palpite com os dados corretos")
    void deveSalvarPalpiteComDadosCorretos() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.of(partida));

        when(palpiteRepository.existsByUsuarioAndGrupoAndPartida(
                usuario,
                grupo,
                partida
        )).thenReturn(false);

        when(palpiteRepository.save(any(Palpite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        palpiteService.criar(1L, requestDTO);

        ArgumentCaptor<Palpite> captor =
                ArgumentCaptor.forClass(Palpite.class);

        verify(palpiteRepository).save(captor.capture());

        Palpite palpiteSalvo = captor.getValue();

        assertEquals(usuario, palpiteSalvo.getUsuario());
        assertEquals(grupo, palpiteSalvo.getGrupo());
        assertEquals(partida, palpiteSalvo.getPartida());
        assertEquals(2, palpiteSalvo.getGolsMandante());
        assertEquals(1, palpiteSalvo.getGolsVisitante());
    }

    @Test
    @DisplayName("Não deve criar palpite quando usuário não existe")
    void naoDeveCriarPalpiteQuandoUsuarioNaoExiste() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNaoExisteException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(grupoRepository, never()).findById(any());
        verify(partidaRepository, never()).findById(any());
        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve criar palpite quando grupo não existe")
    void naoDeveCriarPalpiteQuandoGrupoNaoExiste() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(partidaRepository, never()).findById(any());
        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve criar palpite quando partida não existe")
    void naoDeveCriarPalpiteQuandoPartidaNaoExiste() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                PartidaNaoEncontradaException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve criar palpite quando usuário não participa do grupo")
    void naoDeveCriarPalpiteQuandoUsuarioNaoParticipaGrupo() {
        grupo.getParticipantes().remove(usuario);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.of(partida));

        assertThrows(
                UsuarioNaoParticipaGrupoException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve criar palpite para partida de outro campeonato")
    void naoDeveCriarPalpiteParaPartidaDeOutroCampeonato() {
        partida.setCampeonato(outroCampeonato);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.of(partida));

        assertThrows(
                PartidaInvalidaException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve permitir palpite duplicado no mesmo grupo e partida")
    void naoDevePermitirPalpiteDuplicado() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(partidaRepository.findById(100L))
                .thenReturn(Optional.of(partida));

        when(palpiteRepository.existsByUsuarioAndGrupoAndPartida(
                usuario,
                grupo,
                partida
        )).thenReturn(true);

        assertThrows(
                PalpiteJaExisteException.class,
                () -> palpiteService.criar(1L, requestDTO)
        );

        verify(palpiteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve listar palpites do grupo")
    void deveListarPalpitesDoGrupo() {
        Palpite palpite = Palpite.builder()
                .id(10L)
                .usuario(usuario)
                .grupo(grupo)
                .partida(partida)
                .golsMandante(2)
                .golsVisitante(1)
                .build();

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(palpiteRepository.findByGrupo(grupo))
                .thenReturn(List.of(palpite));

        List<PalpiteResponseDTO> resultado =
                palpiteService.listar(1L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).id());
        assertEquals(2, resultado.get(0).golsMandante());
        assertEquals(1, resultado.get(0).golsVisitante());

        verify(palpiteRepository).findByGrupo(grupo);
    }

    @Test
    @DisplayName("Não deve listar palpites quando grupo não existe")
    void naoDeveListarQuandoGrupoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> palpiteService.listar(1L)
        );

        verify(palpiteRepository, never()).findByGrupo(any());
    }

    @Test
    @DisplayName("Deve buscar palpite por id")
    void deveBuscarPalpitePorId() {
        Palpite palpite = Palpite.builder()
                .id(10L)
                .usuario(usuario)
                .grupo(grupo)
                .partida(partida)
                .golsMandante(2)
                .golsVisitante(1)
                .build();

        when(palpiteRepository.findById(10L))
                .thenReturn(Optional.of(palpite));

        PalpiteResponseDTO response =
                palpiteService.buscar(10L);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(1L, response.usuarioId());
        assertEquals(1L, response.grupoId());
        assertEquals(100L, response.partidaId());
    }

    @Test
    @DisplayName("Não deve buscar palpite inexistente")
    void naoDeveBuscarPalpiteInexistente() {
        when(palpiteRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                PalpiteNaoEncontradoException.class,
                () -> palpiteService.buscar(10L)
        );
    }
}