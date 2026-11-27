package cl.corpaliv.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.corpaliv.auth.dto.LoginRequest;
import cl.corpaliv.auth.dto.SesionResponse;
import cl.corpaliv.auth.dto.UsuarioResponse;
import cl.corpaliv.auth.exception.ApiException;
import cl.corpaliv.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas del contrato HTTP de /api/auth (códigos y cuerpo JSON) con el servicio simulado. */
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuthService servicio;

    @Test
    void loginCorrectoResponde200ConElToken() throws Exception {
        when(servicio.login(any(LoginRequest.class))).thenReturn(new SesionResponse("jwt.token.ok", "Bearer",
                "Administrador CORPALIV", "admin@corpaliv.cl", "ADMINISTRADOR", "Administrador", 1L));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@corpaliv.cl\",\"clave\":\"admin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.token.ok"))
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
                .andExpect(jsonPath("$.rolEtiqueta").value("Administrador"));
    }

    @Test
    void loginConCredencialesIncorrectasResponde401() throws Exception {
        when(servicio.login(any(LoginRequest.class)))
                .thenThrow(ApiException.noAutorizado("Correo o contraseña incorrectos"));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@corpaliv.cl\",\"clave\":\"otra\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void loginConCamposVaciosResponde400ConDetallePorCampo() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"\",\"clave\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos"))
                .andExpect(jsonPath("$.detalles.correo").value("Ingresa tu correo"))
                .andExpect(jsonPath("$.detalles.clave").value("Ingresa tu contraseña"));

        verify(servicio, never()).login(any());
    }

    @Test
    void loginConJsonIlegibleResponde400() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{correo:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje")
                        .value("El cuerpo de la solicitud es ilegible o tiene valores no permitidos"));
    }

    @Test
    void meConTokenValidoEntregaElPerfil() throws Exception {
        when(servicio.perfil("abc.def.ghi")).thenReturn(
                new UsuarioResponse("Administrador CORPALIV", "admin@corpaliv.cl", "ADMINISTRADOR", "Administrador"));

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("admin@corpaliv.cl"))
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"));
    }

    @Test
    void meSinCabeceraResponde401() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Falta el token Bearer en la cabecera Authorization"));
    }

    @Test
    void meConCabeceraSinBearerResponde401() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Basic YWRtaW46YWRtaW4="))
                .andExpect(status().isUnauthorized());

        verify(servicio, never()).perfil(any());
    }
}
