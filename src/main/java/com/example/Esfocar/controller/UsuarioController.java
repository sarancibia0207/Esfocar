package com.example.Esfocar.controller;

import com.example.Esfocar.dto.LoginRequest;
import com.example.Esfocar.dto.PerfilRequest;
import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping
    public List<Usuario> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@Valid @RequestBody Usuario u) { return service.registrar(u); }

    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest r) {
        return service.login(r.correo(), r.password());
    }

    @PutMapping("/{id}/perfil")
    public Usuario perfil(@PathVariable Long id, @RequestBody PerfilRequest p) {
        return service.actualizarPerfil(id, p);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}