package com.example.Esfocar.service;

import com.example.Esfocar.model.Documento;
import com.example.Esfocar.repository.DocumentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceTest {

    @Mock DocumentoRepository repo;
    @InjectMocks DocumentoService service;

    private Documento doc(String uri) {
        Documento d = new Documento();
        d.setUri(uri);
        d.setNombre("Informe.pdf");
        return d;
    }

    @Test
    void listar_sinFiltro_devuelveTodos() {
        when(repo.findAll()).thenReturn(List.of(doc("a"), doc("b")));
        assertEquals(2, service.listar(null).size());
    }

    @Test
    void listar_conUsuario_filtra() {
        when(repo.findByUsuarioId(5L)).thenReturn(List.of(doc("a")));
        assertEquals(1, service.listar(5L).size());
        verify(repo, never()).findAll();
    }

    @Test
    void crear_guardaCuandoNoExiste() {
        Documento d = doc("a");
        when(repo.existsByUriAndUsuarioId("a", null)).thenReturn(false);
        when(repo.save(d)).thenReturn(d);
        assertEquals("a", service.crear(d).getUri());
    }

    @Test
    void crear_uriDuplicada_lanza409() {
        when(repo.existsByUriAndUsuarioId("a", null)).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.crear(doc("a")));
        assertEquals(409, ex.getStatusCode().value());
        verify(repo, never()).save(any());
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obtener(9L));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void actualizar_modificaCampos() {
        when(repo.findById(1L)).thenReturn(Optional.of(doc("a")));
        when(repo.save(any(Documento.class))).thenAnswer(i -> i.getArgument(0));

        Documento datos = new Documento();
        datos.setAlumno("Juan");
        datos.setNota("6,5");
        datos.setNotaGuardada("6.50");
        datos.setObservacion("Bien");

        Documento r = service.actualizar(1L, datos);
        assertEquals("Juan", r.getAlumno());
        assertEquals("6.50", r.getNotaGuardada());
    }

    @Test
    void actualizar_notaFueraDeRango_lanza400() {
        Documento datos = new Documento();
        datos.setNotaGuardada("8");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.actualizar(1L, datos));
        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void actualizar_notaNoNumerica_lanza400() {
        Documento datos = new Documento();
        datos.setNotaGuardada("abc");
        assertThrows(ResponseStatusException.class, () -> service.actualizar(1L, datos));
    }

    @Test
    void eliminar_existente_borra() {
        when(repo.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void eliminar_inexistente_lanza404() {
        when(repo.existsById(1L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.eliminar(1L));
    }
}