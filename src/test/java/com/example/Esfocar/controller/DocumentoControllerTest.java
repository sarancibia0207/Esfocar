package com.example.Esfocar.controller;

import com.example.Esfocar.model.Documento;
import com.example.Esfocar.service.DocumentoService;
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
class DocumentoControllerTest {

    @Mock DocumentoService service;
    @InjectMocks DocumentoController controller;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void get_devuelveLista() throws Exception {
        Documento d = new Documento();
        d.setUri("a");
        d.setNombre("Informe.pdf");
        when(service.listar(null)).thenReturn(List.of(d));

        mockMvc.perform(get("/api/documentos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Informe.pdf"));
    }

    @Test
    void post_valido_devuelve201() throws Exception {
        Documento d = new Documento();
        d.setUri("a");
        d.setNombre("Informe.pdf");
        when(service.crear(any())).thenReturn(d);

        mockMvc.perform(post("/api/documentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"uri\":\"a\",\"nombre\":\"Informe.pdf\"}"))
            .andExpect(status().isCreated());
    }

    @Test
    void post_sinNombre_devuelve400() throws Exception {
        mockMvc.perform(post("/api/documentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"uri\":\"a\"}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void get_inexistente_devuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mockMvc.perform(get("/api/documentos/9")).andExpect(status().isNotFound());
    }

    @Test
    void delete_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/documentos/1")).andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}