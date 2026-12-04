package com.example.Esfocar.controller;

import com.example.Esfocar.config.ManejadorErrores;
import com.example.Esfocar.model.Rubrica;
import com.example.Esfocar.service.RubricaService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RubricaControllerTest {

    @Mock RubricaService service;
    @InjectMocks RubricaController controller;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new ManejadorErrores()).build();
    }

    private Rubrica rubrica(String nombre) {
        Rubrica r = new Rubrica();
        r.setNombre(nombre);
        return r;
    }

    @Test
    void get_devuelveLista() throws Exception {
        when(service.listar()).thenReturn(List.of(rubrica("Informe Final")));
        mockMvc.perform(get("/api/rubricas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Informe Final"));
    }

    @Test
    void get_porId_inexistente_devuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "no existe"));
        mockMvc.perform(get("/api/rubricas/9")).andExpect(status().isNotFound());
    }

    @Test
    void post_valido_devuelve201() throws Exception {
        when(service.crear(any(Rubrica.class))).thenReturn(rubrica("Informe Final"));
        mockMvc.perform(post("/api/rubricas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Informe Final\",\"criterios\":[{\"nombre\":\"Contenido\",\"puntaje\":10,\"porcentaje\":100}]}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Informe Final"));
    }

    @Test
    void post_sinNombre_devuelve400ConMensaje() throws Exception {
        mockMvc.perform(post("/api/rubricas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\",\"criterios\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
        verify(service, never()).crear(any());
    }

    @Test
    void put_actualiza() throws Exception {
        when(service.actualizar(eq(1L), any(Rubrica.class))).thenReturn(rubrica("Editada"));
        mockMvc.perform(put("/api/rubricas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Editada\",\"criterios\":[]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Editada"));
    }

    @Test
    void delete_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/rubricas/1")).andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}
