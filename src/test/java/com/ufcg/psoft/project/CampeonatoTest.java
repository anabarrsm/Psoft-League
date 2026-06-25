package com.ufcg.psoft.project;

import com.ufcg.psoft.project.model.Usuario;
import com.ufcg.psoft.project.repository.UsuarioRepository;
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
class CampeonatoTest {

    @InjectMocks private LigaServiceImpl ligaService;
    @Mock private UsuarioRepository usuarioRepository;

    @Test
    void testUsuarioComumNaoPodeMudarStatusCampeonato() {
        Usuario comum = Usuario.builder().id(2L).perfil(Usuario.Perfil.PADRAO).build();
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(comum));

        assertThrows(ProjectException.class, () -> ligaService.alternarAtivacaoCampeonato("61", true, 2L));
    }
}