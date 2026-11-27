package cl.corpaliv.auth.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.auth.model.Rol;
import cl.corpaliv.auth.model.Usuario;
import cl.corpaliv.auth.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthConfigTest {

    @Mock
    private UsuarioRepository repositorio;

    private final AuthConfig config = new AuthConfig();
    private final PasswordEncoder encoder = config.passwordEncoder();

    @Test
    void elEncoderEsBCryptYVerificaLaClave() {
        String hash = encoder.encode("admin");

        assertTrue(hash.startsWith("$2"));
        assertTrue(encoder.matches("admin", hash));
    }

    @Test
    void creaElAdministradorSiNoExiste() throws Exception {
        when(repositorio.findByCorreoIgnoreCase("admin@corpaliv.cl")).thenReturn(Optional.empty());
        CommandLineRunner runner = config.crearAdministrador(repositorio, encoder,
                "Administrador CORPALIV", "admin@corpaliv.cl", "admin");

        runner.run();

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repositorio).save(captor.capture());
        Usuario guardado = captor.getValue();
        assertEquals("Administrador CORPALIV", guardado.getNombre());
        assertEquals("admin@corpaliv.cl", guardado.getCorreo());
        assertEquals(Rol.ADMINISTRADOR, guardado.getRol());
        assertTrue(encoder.matches("admin", guardado.getClaveHash()));
    }

    @Test
    void noDuplicaElAdministradorSiYaExiste() throws Exception {
        when(repositorio.findByCorreoIgnoreCase("admin@corpaliv.cl")).thenReturn(Optional.of(
                new Usuario("Administrador CORPALIV", "admin@corpaliv.cl", "hash", Rol.ADMINISTRADOR)));
        CommandLineRunner runner = config.crearAdministrador(repositorio, encoder,
                "Administrador CORPALIV", "admin@corpaliv.cl", "admin");

        runner.run();

        verify(repositorio, never()).save(any());
    }
}
