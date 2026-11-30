package com.example.Esfocar.controller;

import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock UsuarioService service;
    @InjectMocks UsuarioController controller;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void login_noExponeLaPassword() throws Exception {
        Usuario u = new Usuario();
        u.setNombre("Demo");
        u.setPassword("HASH");
        when(service.login("demo@esfocar.cl", "Esfocar123")).thenReturn(u);

        mockMvc.perform(post("/api/usuarios/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"demo@esfocar.cl\",\"password\":\"Esfocar123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Demo"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void login_claveIncorrecta_devuelve401() throws Exception {
        when(service.login(any(), any()))
            .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Datos incorrectos"));

        mockMvc.perform(post("/api/usuarios/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"demo@esfocar.cl\",\"password\":\"mala\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void registrar_valido_devuelve201() throws Exception {
        Usuario u = new Usuario();
        u.setNombre("Ana");
        when(service.registrar(any())).thenReturn(u);

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"ana@esfocar.cl\",\"password\":\"12345678\"}"))
            .andExpect(status().isCreated());
    }

    @Test
    void registrar_correoInvalido_devuelve400() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"mal\",\"password\":\"12345678\"}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void registrar_claveCorta_devuelve400() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"ana@esfocar.cl\",\"password\":\"123\"}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
