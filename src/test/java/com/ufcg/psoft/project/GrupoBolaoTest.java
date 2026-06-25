package com.ufcg.psoft.project;

import com.ufcg.psoft.project.model.*;
import com.ufcg.psoft.project.repository.*;
import com.ufcg.psoft.project.service.LigaServiceImpl;
import com.ufcg.psoft.project.exception.ProjectException;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
class GrupoBolaoTest {

    @InjectMocks private LigaServiceImpl ligaService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CampeonatoRepository campeonatoRepository;

    @Test
    void testGrupoEmCampeonatoInativoLancaProjectException() {
        Usuario criador = Usuario.builder().id(1L).build();
        Campeonato campInativo = Campeonato.builder().id("id-externo").ativo(false).build();
        GrupoBolao grupo = GrupoBolao.builder().campeonato(campInativo).build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(criador));
        when(campeonatoRepository.findById("id-externo")).thenReturn(Optional.of(campInativo));

        assertThrows(ProjectException.class, () -> ligaService.criarGrupo(grupo, 1L));
    }
}