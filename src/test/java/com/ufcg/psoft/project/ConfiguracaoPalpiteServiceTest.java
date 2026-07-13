package com.ufcg.psoft.project;

import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPalpiteResponseDTO;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteInvalidaException;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteJaExisteException;
import com.ufcg.psoft.project.exception.ConfiguracaoPalpiteNaoEncontradaException;
import com.ufcg.psoft.project.exception.GrupoNaoEncontradoException;
import com.ufcg.psoft.project.exception.UsuarioNaoOrganizadorException;
import com.ufcg.psoft.project.model.ConfiguracaoPalpite;
import com.ufcg.psoft.project.service.ConfiguracaoPalpiteService;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.ConfiguracaoPalpiteRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes da configuracao de abertura e fechamento - US10")
class ConfiguracaoPalpiteServiceTest {

    @Mock
    private ConfiguracaoPalpiteRepository configuracaoRepository;

    @Mock
    private GrupoBolaoRepository grupoRepository;

    @InjectMocks
    private ConfiguracaoPalpiteService service;

    private Usuario organizador;
    private Usuario outroUsuario;
    private GrupoBolao grupo;
    private ConfiguracaoPalpiteRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        organizador = Usuario.builder()
                .id(1L)
                .nome("Ana")
                .endereco("Campina Grande")
                .codigo("123456")
                .email("ana@email.com")
                .username("ana")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        outroUsuario = Usuario.builder()
                .id(2L)
                .nome("Maria")
                .endereco("Joao Pessoa")
                .codigo("654321")
                .email("maria@email.com")
                .username("maria")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        grupo = GrupoBolao.builder()
                .id(1L)
                .nome("Bolao UFCG")
                .criador(organizador)
                .privacidade(GrupoBolao.Privacidade.PUBLICO)
                .limiteParticipantes(10)
                .build();

        requestDTO = new ConfiguracaoPalpiteRequestDTO(
                120,
                30
        );
    }

    @Test
    @DisplayName("Deve criar configuracao valida")
    void deveCriarConfiguracaoValida() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        when(configuracaoRepository.save(
                any(ConfiguracaoPalpite.class)
        )).thenAnswer(invocation -> {
            ConfiguracaoPalpite configuracao =
                    invocation.getArgument(0);

            ReflectionTestUtils.setField(
                    configuracao,
                    "id",
                    10L
            );

            return configuracao;
        });

        ConfiguracaoPalpiteResponseDTO response =
                service.criar(
                        1L,
                        organizador,
                        requestDTO
                );

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(1L, response.grupoId());
        assertEquals(120, response.minutosAbertura());
        assertEquals(30, response.minutosFechamento());

        verify(configuracaoRepository)
                .save(any(ConfiguracaoPalpite.class));
    }

    @Test
    @DisplayName("Deve salvar configuracao com dados corretos")
    void deveSalvarConfiguracaoComDadosCorretos() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        when(configuracaoRepository.save(
                any(ConfiguracaoPalpite.class)
        )).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        service.criar(
                1L,
                organizador,
                requestDTO
        );

        ArgumentCaptor<ConfiguracaoPalpite> captor =
                ArgumentCaptor.forClass(
                        ConfiguracaoPalpite.class
                );

        verify(configuracaoRepository)
                .save(captor.capture());

        ConfiguracaoPalpite configuracao =
                captor.getValue();

        assertEquals(grupo, configuracao.getGrupo());
        assertEquals(
                120,
                configuracao.getMinutosAbertura()
        );
        assertEquals(
                30,
                configuracao.getMinutosFechamento()
        );
    }

    @Test
    @DisplayName("Nao deve criar para grupo inexistente")
    void naoDeveCriarParaGrupoInexistente() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> service.criar(
                        1L,
                        organizador,
                        requestDTO
                )
        );

        verify(configuracaoRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("Nao organizador nao pode criar configuracao")
    void naoOrganizadorNaoPodeCriarConfiguracao() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                UsuarioNaoOrganizadorException.class,
                () -> service.criar(
                        1L,
                        outroUsuario,
                        requestDTO
                )
        );

        verify(configuracaoRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("Nao deve criar configuracao duplicada")
    void naoDeveCriarConfiguracaoDuplicada() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(true);

        assertThrows(
                ConfiguracaoPalpiteJaExisteException.class,
                () -> service.criar(
                        1L,
                        organizador,
                        requestDTO
                )
        );

        verify(configuracaoRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("Abertura deve ser maior que fechamento")
    void aberturaDeveSerMaiorQueFechamento() {
        ConfiguracaoPalpiteRequestDTO dtoInvalido =
                new ConfiguracaoPalpiteRequestDTO(
                        30,
                        60
                );

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        assertThrows(
                ConfiguracaoPalpiteInvalidaException.class,
                () -> service.criar(
                        1L,
                        organizador,
                        dtoInvalido
                )
        );

        verify(configuracaoRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("Nao aceita abertura igual ao fechamento")
    void naoAceitaAberturaIgualFechamento() {
        ConfiguracaoPalpiteRequestDTO dtoInvalido =
                new ConfiguracaoPalpiteRequestDTO(
                        30,
                        30
                );

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        assertThrows(
                ConfiguracaoPalpiteInvalidaException.class,
                () -> service.criar(
                        1L,
                        organizador,
                        dtoInvalido
                )
        );
    }

    @Test
    @DisplayName("Deve atualizar configuracao")
    void deveAtualizarConfiguracao() {
        ConfiguracaoPalpite configuracao =
                new ConfiguracaoPalpite(
                        grupo,
                        120,
                        30
                );

        ReflectionTestUtils.setField(
                configuracao,
                "id",
                10L
        );

        ConfiguracaoPalpiteRequestDTO novoDTO =
                new ConfiguracaoPalpiteRequestDTO(
                        180,
                        60
                );

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.of(configuracao));

        when(configuracaoRepository.save(configuracao))
                .thenReturn(configuracao);

        ConfiguracaoPalpiteResponseDTO response =
                service.atualizar(
                        1L,
                        organizador,
                        novoDTO
                );

        assertEquals(
                180,
                response.minutosAbertura()
        );

        assertEquals(
                60,
                response.minutosFechamento()
        );

        verify(configuracaoRepository)
                .save(configuracao);
    }

    @Test
    @DisplayName("Nao organizador nao pode atualizar")
    void naoOrganizadorNaoPodeAtualizar() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                UsuarioNaoOrganizadorException.class,
                () -> service.atualizar(
                        1L,
                        outroUsuario,
                        requestDTO
                )
        );

        verify(configuracaoRepository, never())
                .findByGrupo(any());
    }

    @Test
    @DisplayName("Nao pode atualizar configuracao inexistente")
    void naoPodeAtualizarConfiguracaoInexistente() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.empty());

        assertThrows(
                ConfiguracaoPalpiteNaoEncontradaException.class,
                () -> service.atualizar(
                        1L,
                        organizador,
                        requestDTO
                )
        );

        verify(configuracaoRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("Deve buscar configuracao")
    void deveBuscarConfiguracao() {
        ConfiguracaoPalpite configuracao =
                new ConfiguracaoPalpite(
                        grupo,
                        120,
                        30
                );

        ReflectionTestUtils.setField(
                configuracao,
                "id",
                10L
        );

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.of(configuracao));

        ConfiguracaoPalpiteResponseDTO response =
                service.buscar(1L);

        assertEquals(10L, response.id());
        assertEquals(1L, response.grupoId());
        assertEquals(
                120,
                response.minutosAbertura()
        );
        assertEquals(
                30,
                response.minutosFechamento()
        );
    }

    @Test
    @DisplayName("Nao deve buscar configuracao inexistente")
    void naoDeveBuscarConfiguracaoInexistente() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.empty());

        assertThrows(
                ConfiguracaoPalpiteNaoEncontradaException.class,
                () -> service.buscar(1L)
        );
    }
}