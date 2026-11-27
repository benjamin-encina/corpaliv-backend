package cl.corpaliv.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.corpaliv.auth.model.Rol;
import cl.corpaliv.auth.model.Usuario;
import cl.corpaliv.auth.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Levanta el contexto completo con H2 en memoria y comprueba que se sembró el administrador. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:auth-test;DB_CLOSE_DELAY=-1")
class AuthServiceApplicationTest {

    @Autowired
    private UsuarioRepository repositorio;

    @Test
    void contextoLevantaYCreaElAdministradorDeDemo() {
        Usuario admin = repositorio.findByCorreoIgnoreCase("ADMIN@corpaliv.cl").orElseThrow();

        assertEquals(Rol.ADMINISTRADOR, admin.getRol());
        assertTrue(admin.getId() > 0);
    }

    @Test
    void mainArrancaLaAplicacion() {
        AuthServiceApplication.main(new String[] {
                "--server.port=0",
                "--spring.datasource.url=jdbc:h2:mem:auth-main;DB_CLOSE_DELAY=-1",
                "--spring.main.web-application-type=none"});
    }
}
