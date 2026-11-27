package cl.corpaliv.oportunidades.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ApiExceptionTest {

    @Test
    void solicitudInvalidaEsUn400ConDetalles() {
        ApiException e = ApiException.solicitudInvalida("Datos inválidos", Map.of("titulo", "Campo obligatorio"));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertEquals("Campo obligatorio", e.getDetalles().get("titulo"));
    }

    @Test
    void elManejadorConvierteLaExcepcionEnErrorResponse() {
        ResponseEntity<ErrorResponse> r = new GlobalExceptionHandler()
                .manejarApi(ApiException.prohibido("Solo un administrador puede realizar esta operación"));

        assertEquals(403, r.getBody().status());
        assertEquals("Forbidden", r.getBody().error());
        assertNull(r.getBody().detalles());
    }
}
