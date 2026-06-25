package com.ufcg.psoft.project;

import com.ufcg.psoft.project.model.Campeonato;
import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.CampeonatoRepository;
import com.ufcg.psoft.project.repository.UsuarioRepository;
import com.ufcg.psoft.project.service.LigaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampeonatoTest {

    @InjectMocks private LigaServiceImpl ligaService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CampeonatoRepository campeonatoRepository;

    private Usuario admin;
    private Usuario usuarioComum;
    private Campeonato campeonato;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        admin = Usuario.builder().id(1L).nome("Admin").perfil(Usuario.Perfil.ADMIN).build();
        usuarioComum = Usuario.builder().id(2L).nome("Mário").perfil(Usuario.Perfil.PADRAO).build();
        campeonato = Campeonato.builder().id("61").nome("Brasileirão").ativo(false).build();
    }

    @Test
    void testAdminConsegueAtivarCampeonato() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(campeonatoRepository.findById("61")).thenReturn(Optional.of(campeonato));
        when(campeonatoRepository.save(any(Campeonato.class))).thenAnswer(i -> i.getArguments()[0]);

        Campeonato resultado = ligaService.alternarAtivacaoCampeonato("61", true, 1L);
        
        assertTrue(resultado.isAtivo());
    }

    @Test
    void testUsuarioComumNaoPodeAtivarCampeonatoLancaSecurityException() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuarioComum));
        assertThrows(SecurityException.class, () -> ligaService.alternarAtivacaoCampeonato("61", true, 2L));
    }
}