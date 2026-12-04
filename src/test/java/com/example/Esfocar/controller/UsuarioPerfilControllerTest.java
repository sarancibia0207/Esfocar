package com.example.Esfocar.controller;

import com.example.Esfocar.dto.PerfilRequest;
import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UsuarioPerfilControllerTest {

    @Mock UsuarioService service;
    @InjectMocks UsuarioController controller;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void perfil_actualizaYDevuelveAsignaturas() throws Exception {
        Usuario u = new Usuario();
        u.setNombre("Nuevo");
        u.setAsignaturasImpartidas(List.of("Ramo A"));
        when(service.actualizarPerfil(eq(1L), any(PerfilRequest.class))).thenReturn(u);

        mockMvc.perform(put("/api/usuarios/1/perfil")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Nuevo\",\"asignaturasImpartidas\":[\"Ramo A\"]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Nuevo"))
            .andExpect(jsonPath("$.asignaturasImpartidas[0]").value("Ramo A"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }
}
