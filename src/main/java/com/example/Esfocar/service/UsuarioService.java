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
        u.setEspecialidad(p.especialidad());
        u.setDepartamentoAcademico(p.departamentoAcademico());
        return repo.save(u);
    }

    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }
}