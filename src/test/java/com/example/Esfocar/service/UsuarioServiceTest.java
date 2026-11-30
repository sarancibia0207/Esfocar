package com.example.Esfocar.service;

import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock UsuarioRepository repo;
    @Mock PasswordEncoder encoder;
    @InjectMocks UsuarioService service;

    private Usuario nuevo() {
        Usuario u = new Usuario();
        u.setNombre("Demo");
        u.setCorreo(" Demo@Esfocar.cl ");
        u.setPassword("Esfocar123");
        return u;
    }

    @Test
    void registrar_normalizaCorreoYEncriptaClave() {
        when(repo.existsByCorreo("demo@esfocar.cl")).thenReturn(false);
        when(encoder.encode("Esfocar123")).thenReturn("HASH");
        when(repo.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        Usuario r = service.registrar(nuevo());
        assertEquals("demo@esfocar.cl", r.getCorreo());
        assertEquals("HASH", r.getPassword());
    }

    @Test
    void registrar_correoDuplicado_lanza409() {
        when(repo.existsByCorreo("demo@esfocar.cl")).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.registrar(nuevo()));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void login_correcto_devuelveUsuario() {
        Usuario guardado = new Usuario();
        guardado.setNombre("Demo");
        guardado.setPassword("HASH");
        when(repo.findByCorreo("demo@esfocar.cl")).thenReturn(Optional.of(guardado));
        when(encoder.matches("Esfocar123", "HASH")).thenReturn(true);

        assertEquals("Demo", service.login("Demo@esfocar.cl", "Esfocar123").getNombre());
    }

    @Test
    void login_claveIncorrecta_lanza401() {
        Usuario guardado = new Usuario();
        guardado.setPassword("HASH");
        when(repo.findByCorreo("demo@esfocar.cl")).thenReturn(Optional.of(guardado));
        when(encoder.matches("mala", "HASH")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.login("demo@esfocar.cl", "mala"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void login_usuarioInexistente_lanza401() {
        when(repo.findByCorreo("x@x.cl")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.login("x@x.cl", "12345678"));
    }
}