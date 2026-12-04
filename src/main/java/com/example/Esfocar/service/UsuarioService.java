package com.example.Esfocar.service;

import com.example.Esfocar.dto.PerfilRequest;
import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public List<Usuario> listar() { return repo.findAll(); }

    public Usuario obtener(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe"));
    }

    public Usuario registrar(Usuario u) {
        String correo = u.getCorreo().trim().toLowerCase();
        if (repo.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya existe");
        }
        u.setId(null);
        u.setCorreo(correo);
        u.setPassword(encoder.encode(u.getPassword()));
        return repo.save(u);
    }

    public Usuario login(String correo, String password) {
        Usuario u = repo.findByCorreo(correo.trim().toLowerCase()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Datos incorrectos"));
        if (!encoder.matches(password, u.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Datos incorrectos");
        }
        return u;
    }

    public Usuario actualizarPerfil(Long id, PerfilRequest p) {
        Usuario u = obtener(id);
        if (p.nombre() != null && !p.nombre().isBlank()) u.setNombre(p.nombre().trim());
        if (p.rango() != null && !p.rango().isBlank()) u.setRango(p.rango().trim());
        if (p.cargo() != null && !p.cargo().isBlank()) u.setCargo(p.cargo().trim());
        if (p.reparticion() != null) u.setReparticion(p.reparticion().trim());
        if (p.departamentoAcademico() != null) u.setDepartamentoAcademico(p.departamentoAcademico().trim());
        if (p.especialidad() != null) u.setEspecialidad(p.especialidad().trim());
        if (p.asignaturasImpartidas() != null) {
            // Se modifica la misma colección (no se reemplaza) por ser @ElementCollection
            u.getAsignaturasImpartidas().clear();
            u.getAsignaturasImpartidas().addAll(p.asignaturasImpartidas());
        }
        return repo.save(u);
    }

    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }
}