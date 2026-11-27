package cl.corpaliv.auth.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Casos del manejador que no se alcanzan desde AuthController (no tiene parámetros de ruta). */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler manejador = new GlobalExceptionHandler();

    @Test
    void tipoDeParametroInvalidoResponde400ConElNombre() {
        MethodArgumentTypeMismatchException e = mock(MethodArgumentTypeMismatchException.class);
        when(e.getName()).thenReturn("id");

        ResponseEntity<ErrorResponse> respuesta = manejador.manejarTipoParametro(e);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Parámetro inválido: id", respuesta.getBody().mensaje());
        assertEquals("Bad Request", respuesta.getBody().error());
    }

    @Test
    void apiExceptionConservaSuCodigoYDetalles() {
        ResponseEntity<ErrorResponse> respuesta = manejador.manejarApi(
                ApiException.solicitudInvalida("Datos inválidos", Map.of("correo", "Correo inválido")));

        assertEquals(400, respuesta.getBody().status());
        assertEquals("Correo inválido", respuesta.getBody().detalles().get("correo"));
    }

    @Test
    void fabricasDeApiExceptionAsignanElCodigoCorrecto() {
        assertEquals(HttpStatus.NOT_FOUND, ApiException.noEncontrado("x").getStatus());
        assertEquals(HttpStatus.FORBIDDEN, ApiException.prohibido("x").getStatus());
        assertEquals(HttpStatus.UNAUTHORIZED, ApiException.noAutorizado("x").getStatus());
        assertNull(ApiException.noAutorizado("x").getDetalles());
    }
}
