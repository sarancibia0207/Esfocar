package com.example.Esfocar.service;

import com.example.Esfocar.model.Criterio;
import com.example.Esfocar.model.Rubrica;
import com.example.Esfocar.repository.RubricaRepository;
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
class RubricaServiceTest {

    @Mock RubricaRepository repo;
    @InjectMocks RubricaService service;

    private Criterio criterio(Long id, String nombre) {
        Criterio c = new Criterio();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    private Rubrica rubrica(String nombre, Criterio... criterios) {
        Rubrica r = new Rubrica();
        r.setNombre(nombre);
        r.getCriterios().addAll(List.of(criterios));
        return r;
    }

    @Test
    void listar_devuelveTodas() {
        when(repo.findAll()).thenReturn(List.of(rubrica("A"), rubrica("B")));
        assertEquals(2, service.listar().size());
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obtener(9L));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void crear_limpiaIdsYGuarda() {
        Rubrica r = rubrica("Informe", criterio(77L, "Ortografía"));
        r.setId(55L);
        when(repo.save(any(Rubrica.class))).thenAnswer(i -> i.getArgument(0));

        Rubrica creada = service.crear(r);

        assertNull(creada.getId());
        assertNull(creada.getCriterios().get(0).getId());
    }

    @Test
    void actualizar_reemplazaNombreYCriterios() {
        Rubrica actual = rubrica("Vieja", criterio(1L, "Viejo"));
        when(repo.findById(1L)).thenReturn(Optional.of(actual));
        when(repo.save(any(Rubrica.class))).thenAnswer(i -> i.getArgument(0));

        Rubrica datos = rubrica("Nueva", criterio(1L, "Contenido"), criterio(null, "Formato"));
        Rubrica r = service.actualizar(1L, datos);

        assertEquals("Nueva", r.getNombre());
        assertEquals(2, r.getCriterios().size());
        assertEquals("Contenido", r.getCriterios().get(0).getNombre());
        assertNull(r.getCriterios().get(0).getId());
    }

    @Test
    void actualizar_inexistente_lanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.actualizar(9L, rubrica("X")));
    }

    @Test
    void eliminar_existente_loBorra() {
        when(repo.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void eliminar_inexistente_lanza404() {
        when(repo.existsById(9L)).thenReturn(false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.eliminar(9L));
        assertEquals(404, ex.getStatusCode().value());
        verify(repo, never()).deleteById(any());
    }
}
