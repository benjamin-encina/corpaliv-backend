package cl.corpaliv.oportunidades.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.corpaliv.oportunidades.dto.OportunidadRequest;
import cl.corpaliv.oportunidades.dto.OportunidadResponse;
import cl.corpaliv.oportunidades.exception.ApiException;
import cl.corpaliv.oportunidades.security.JwtVerificador;
import cl.corpaliv.oportunidades.service.OportunidadService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Contrato HTTP de /api/oportunidades con el servicio simulado. Usa el AdminInterceptor y el
 * JwtVerificador reales para comprobar los permisos (GET público; POST/PUT/DELETE solo administrador).
 */
@WebMvcTest(OportunidadController.class)
@Import(JwtVerificador.class)
@TestPropertySource(properties = "jwt.secret=" + OportunidadControllerTest.SECRETO)
class OportunidadControllerTest {

    static final String SECRETO = "secreto-de-pruebas-que-supera-los-32-bytes-ok";

    private static final String CUERPO_VALIDO = """
            {"titulo":"Taller Alba Lab","categoria":"RSE Empresarial","descripcion":"Capacitación",
             "impactoSocial":"12 jóvenes","imagenUrl":null,"contactoEmail":"rse@corpaliv-demo.cl",
             "metaFinanciamiento":5000000,"montoRecaudado":0}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OportunidadService servicio;

    private static String bearer(String rol) {
        return "Bearer " + Jwts.builder()
                .subject("admin@corpaliv.cl")
                .claim("rol", rol)
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private static OportunidadResponse respuesta(long id) {
        return new OportunidadResponse(id, "Taller Alba Lab", "RSE Empresarial", "Capacitación", "12 jóvenes",
                null, "rse@corpaliv-demo.cl", 5_000_000, 0);
    }

    @Test
    void listarEsPublicoYDevuelveLaLista() throws Exception {
        when(servicio.listar(null)).thenReturn(List.of(respuesta(1), respuesta(2)));

        mvc.perform(get("/api/oportunidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titulo").value("Taller Alba Lab"))
                .andExpect(jsonPath("$[0].metaFinanciamiento").value(5_000_000));
    }

    @Test
    void listarPasaElFiltroDeCategoria() throws Exception {
        when(servicio.listar("RSE Empresarial")).thenReturn(List.of(respuesta(1)));

        mvc.perform(get("/api/oportunidades").param("categoria", "RSE Empresarial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void obtenerPorIdResponde200() throws Exception {
        when(servicio.obtener(1L)).thenReturn(respuesta(1));

        mvc.perform(get("/api/oportunidades/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void obtenerInexistenteResponde404ConFormatoDeError() throws Exception {
        when(servicio.obtener(99L)).thenThrow(ApiException.noEncontrado("No existe la oportunidad con id 99"));

        mvc.perform(get("/api/oportunidades/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje").value("No existe la oportunidad con id 99"));
    }

    @Test
    void obtenerConIdNoNumericoResponde400() throws Exception {
        mvc.perform(get("/api/oportunidades/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Parámetro inválido: id"));
    }

    @Test
    void crearComoAdministradorResponde201ConLocation() throws Exception {
        when(servicio.crear(any(OportunidadRequest.class))).thenReturn(respuesta(7));

        mvc.perform(post("/api/oportunidades")
                        .header("Authorization", bearer("ADMINISTRADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/oportunidades/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void crearSinTokenResponde401SinLlamarAlServicio() throws Exception {
        mvc.perform(post("/api/oportunidades").contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isUnauthorized());

        verify(servicio, never()).crear(any());
    }

    @Test
    void crearConRolSinPermisoResponde403() throws Exception {
        mvc.perform(post("/api/oportunidades")
                        .header("Authorization", bearer("VISITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("Solo un administrador puede realizar esta operación"));
    }

    @Test
    void crearConDatosInvalidosResponde400ConDetalles() throws Exception {
        String invalido = """
                {"titulo":"ab","categoria":"","descripcion":"x","impactoSocial":"y",
                 "contactoEmail":"no-es-correo","metaFinanciamiento":0,"montoRecaudado":-1}""";

        mvc.perform(post("/api/oportunidades")
                        .header("Authorization", bearer("ADMINISTRADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                .andExpect(jsonPath("$.detalles.titulo").exists())
                .andExpect(jsonPath("$.detalles.categoria").exists())
                .andExpect(jsonPath("$.detalles.contactoEmail").value("Correo inválido"))
                .andExpect(jsonPath("$.detalles.metaFinanciamiento").value("La meta debe ser mayor a 0"))
                .andExpect(jsonPath("$.detalles.montoRecaudado").value("El monto no puede ser negativo"));
    }

    @Test
    void crearConJsonIlegibleResponde400() throws Exception {
        mvc.perform(post("/api/oportunidades")
                        .header("Authorization", bearer("ADMINISTRADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje")
                        .value("El cuerpo de la solicitud es ilegible o tiene valores no permitidos"));
    }

    @Test
    void actualizarComoAdministradorResponde200() throws Exception {
        when(servicio.actualizar(eq(1L), any(OportunidadRequest.class))).thenReturn(respuesta(1));

        mvc.perform(put("/api/oportunidades/1")
                        .header("Authorization", bearer("ADMINISTRADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Taller Alba Lab"));
    }

    @Test
    void actualizarConTokenAlteradoResponde401() throws Exception {
        mvc.perform(put("/api/oportunidades/1")
                        .header("Authorization", "Bearer token.alterado.xx")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Token inválido o expirado"));
    }

    @Test
    void eliminarComoAdministradorResponde204() throws Exception {
        mvc.perform(delete("/api/oportunidades/1").header("Authorization", bearer("ADMINISTRADOR")))
                .andExpect(status().isNoContent());

        verify(servicio).eliminar(1L);
    }

    @Test
    void eliminarInexistenteResponde404() throws Exception {
        doThrow(ApiException.noEncontrado("No existe la oportunidad con id 9")).when(servicio).eliminar(9L);

        mvc.perform(delete("/api/oportunidades/9").header("Authorization", bearer("ADMINISTRADOR")))
                .andExpect(status().isNotFound());
    }
}
