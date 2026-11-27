package cl.corpaliv.oportunidades;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cl.corpaliv.oportunidades.repository.OportunidadRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Levanta el contexto completo con H2 en memoria y comprueba la siembra inicial. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:oportunidades-test;DB_CLOSE_DELAY=-1")
class OportunidadesServiceApplicationTest {

    @Autowired
    private OportunidadRepository repositorio;

    @Test
    void contextoLevantaYSiembraLasOportunidades() {
        assertEquals(2, repositorio.findAllByOrderByIdAsc().size());
        assertEquals(1, repositorio.findByCategoriaIgnoreCaseOrderByIdAsc("donación directa").size());
    }

    @Test
    void mainArrancaLaAplicacion() {
        OportunidadesServiceApplication.main(new String[] {
                "--server.port=0",
                "--spring.datasource.url=jdbc:h2:mem:oportunidades-main;DB_CLOSE_DELAY=-1",
                "--spring.main.web-application-type=none"});
    }
}
