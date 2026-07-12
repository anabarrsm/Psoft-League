package com.ufcg.psoft.project;

import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoRequestDTO;
import com.ufcg.psoft.project.dto.ConfiguracaoPontuacaoResponseDTO;
import com.ufcg.psoft.project.exception.ConfiguracaoJaExisteException;
import com.ufcg.psoft.project.exception.ConfiguracaoNaoEncontradaException;
import com.ufcg.psoft.project.exception.GrupoNaoEncontradoException;
import com.ufcg.psoft.project.exception.UsuarioNaoOrganizadorException;
import com.ufcg.psoft.project.model.ConfiguracaoPontuacao;
import com.ufcg.psoft.project.service.ConfiguracaoPontuacaoService;
import com.ufcg.psoft.project.model.GrupoBolao;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.ConfiguracaoPontuacaoRepository;
import com.ufcg.psoft.project.repository.GrupoBolaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfiguracaoPontuacaoServiceTest {

    @Mock
    private ConfiguracaoPontuacaoRepository configuracaoRepository;

    @Mock
    private GrupoBolaoRepository grupoRepository;

    @InjectMocks
    private ConfiguracaoPontuacaoService service;

    private Usuario organizador;
    private Usuario outroUsuario;
    private GrupoBolao grupo;
    private ConfiguracaoPontuacaoRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        organizador = Usuario.builder()
                .id(1L)
                .nome("Ana Laura")
                .endereco("Campina Grande")
                .codigo("123456")
                .email("ana@email.com")
                .username("analaura")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        outroUsuario = Usuario.builder()
                .id(2L)
                .nome("Outro Usuario")
                .endereco("Joao Pessoa")
                .codigo("654321")
                .email("outro@email.com")
                .username("outro")
                .perfil(Usuario.Perfil.PADRAO)
                .build();

        grupo = GrupoBolao.builder()
                .id(1L)
                .nome("Bolao UFCG")
                .descricao("Grupo de bolao da UFCG")
                .criador(organizador)
                .privacidade(GrupoBolao.Privacidade.PUBLICO)
                .limiteParticipantes(10)
                .build();

        requestDTO = new ConfiguracaoPontuacaoRequestDTO(
                1L,
                3,
                2,
                5,
                4,
                10
        );
    }

    @Test
    void deveCriarConfiguracaoDePontuacao() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        when(configuracaoRepository.save(any(ConfiguracaoPontuacao.class)))
                .thenAnswer(invocation -> {
                    ConfiguracaoPontuacao configuracao = invocation.getArgument(0);
                    ReflectionTestUtils.setField(configuracao, "id", 1L);
                    return configuracao;
                });

        ConfiguracaoPontuacaoResponseDTO response =
                service.criar(1L, organizador, requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(3, response.pontosVencedor());
        assertEquals(2, response.pontosEmpate());
        assertEquals(5, response.pontosPlacarExato());
        assertEquals(4, response.bonusRodada());
        assertEquals(10, response.bonusMataMata());

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).existsByGrupo(grupo);
        verify(configuracaoRepository).save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void deveSalvarConfiguracaoComOsDadosCorretos() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(false);

        when(configuracaoRepository.save(any(ConfiguracaoPontuacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.criar(1L, organizador, requestDTO);

        ArgumentCaptor<ConfiguracaoPontuacao> captor =
                ArgumentCaptor.forClass(ConfiguracaoPontuacao.class);

        verify(configuracaoRepository).save(captor.capture());

        ConfiguracaoPontuacao configuracaoSalva = captor.getValue();

        assertEquals(grupo, configuracaoSalva.getGrupo());
        assertEquals(3, configuracaoSalva.getPontosVencedor());
        assertEquals(2, configuracaoSalva.getPontosEmpate());
        assertEquals(5, configuracaoSalva.getPontosPlacarExato());
        assertEquals(4, configuracaoSalva.getBonusRodada());
        assertEquals(10, configuracaoSalva.getBonusMataMata());
    }

    @Test
    void naoDeveCriarConfiguracaoQuandoGrupoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> service.criar(1L, organizador, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository, never())
                .existsByGrupo(any(GrupoBolao.class));
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void naoDeveCriarConfiguracaoQuandoUsuarioNaoForOrganizador() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                UsuarioNaoOrganizadorException.class,
                () -> service.criar(1L, outroUsuario, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository, never())
                .existsByGrupo(any(GrupoBolao.class));
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void naoDeveCriarConfiguracaoDuplicada() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.existsByGrupo(grupo))
                .thenReturn(true);

        assertThrows(
                ConfiguracaoJaExisteException.class,
                () -> service.criar(1L, organizador, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).existsByGrupo(grupo);
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void deveAtualizarConfiguracaoDePontuacao() {
        ConfiguracaoPontuacao configuracao =
                new ConfiguracaoPontuacao(
                        grupo,
                        1,
                        1,
                        2,
                        2,
                        5
                );

        ReflectionTestUtils.setField(configuracao, "id", 1L);

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.of(configuracao));

        when(configuracaoRepository.save(configuracao))
                .thenReturn(configuracao);

        ConfiguracaoPontuacaoResponseDTO response =
                service.atualizar(1L, organizador, requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(3, response.pontosVencedor());
        assertEquals(2, response.pontosEmpate());
        assertEquals(5, response.pontosPlacarExato());
        assertEquals(4, response.bonusRodada());
        assertEquals(10, response.bonusMataMata());

        assertEquals(3, configuracao.getPontosVencedor());
        assertEquals(2, configuracao.getPontosEmpate());
        assertEquals(5, configuracao.getPontosPlacarExato());
        assertEquals(4, configuracao.getBonusRodada());
        assertEquals(10, configuracao.getBonusMataMata());

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).findByGrupo(grupo);
        verify(configuracaoRepository).save(configuracao);
    }

    @Test
    void naoDeveAtualizarQuandoGrupoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> service.atualizar(1L, organizador, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository, never())
                .findByGrupo(any(GrupoBolao.class));
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void naoDeveAtualizarQuandoUsuarioNaoForOrganizador() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        assertThrows(
                UsuarioNaoOrganizadorException.class,
                () -> service.atualizar(1L, outroUsuario, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository, never())
                .findByGrupo(any(GrupoBolao.class));
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void naoDeveAtualizarQuandoConfiguracaoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.empty());

        assertThrows(
                ConfiguracaoNaoEncontradaException.class,
                () -> service.atualizar(1L, organizador, requestDTO)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).findByGrupo(grupo);
        verify(configuracaoRepository, never())
                .save(any(ConfiguracaoPontuacao.class));
    }

    @Test
    void deveBuscarConfiguracaoDePontuacao() {
        ConfiguracaoPontuacao configuracao =
                new ConfiguracaoPontuacao(
                        grupo,
                        3,
                        2,
                        5,
                        4,
                        10
                );

        ReflectionTestUtils.setField(configuracao, "id", 1L);

        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.of(configuracao));

        ConfiguracaoPontuacaoResponseDTO response =
                service.buscar(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(3, response.pontosVencedor());
        assertEquals(2, response.pontosEmpate());
        assertEquals(5, response.pontosPlacarExato());
        assertEquals(4, response.bonusRodada());
        assertEquals(10, response.bonusMataMata());

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).findByGrupo(grupo);
    }

    @Test
    void naoDeveBuscarQuandoGrupoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GrupoNaoEncontradoException.class,
                () -> service.buscar(1L)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository, never())
                .findByGrupo(any(GrupoBolao.class));
    }

    @Test
    void naoDeveBuscarQuandoConfiguracaoNaoExiste() {
        when(grupoRepository.findById(1L))
                .thenReturn(Optional.of(grupo));

        when(configuracaoRepository.findByGrupo(grupo))
                .thenReturn(Optional.empty());

        assertThrows(
                ConfiguracaoNaoEncontradaException.class,
                () -> service.buscar(1L)
        );

        verify(grupoRepository).findById(1L);
        verify(configuracaoRepository).findByGrupo(grupo);
    }
}