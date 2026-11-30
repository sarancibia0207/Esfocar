package com.example.Esfocar.controller;

import com.example.Esfocar.model.Rubrica;
import com.example.Esfocar.service.RubricaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rubricas")
public class RubricaController {
    private final RubricaService service;
    public RubricaController(RubricaService service) { this.service = service; }

    @GetMapping
    public List<Rubrica> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Rubrica obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Rubrica crear(@Valid @RequestBody Rubrica r) { return service.crear(r); }

    @PutMapping("/{id}")
    public Rubrica actualizar(@PathVariable Long id, @Valid @RequestBody Rubrica r) {
        return service.actualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}