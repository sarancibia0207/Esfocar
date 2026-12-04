package com.example.Esfocar.service;

import com.example.Esfocar.model.Rubrica;
import com.example.Esfocar.repository.RubricaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class RubricaService {

    private final RubricaRepository repo;

    public RubricaService(RubricaRepository repo) { this.repo = repo; }

    public List<Rubrica> listar() { return repo.findAll(); }

    public Rubrica obtener(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Rúbrica " + id + " no existe"));
    }

    public Rubrica crear(Rubrica r) {
        r.setId(null);
        r.getCriterios().forEach(c -> c.setId(null)); // los criterios siempre se crean nuevos
        return repo.save(r);
    }

    public Rubrica actualizar(Long id, Rubrica datos) {
        Rubrica actual = obtener(id);
        actual.setNombre(datos.getNombre());
        // Se modifica la MISMA lista (no se reemplaza), por el orphanRemoval de la entidad
        actual.getCriterios().clear();
        datos.getCriterios().forEach(c -> c.setId(null)); // evita "detached entity" al reemplazar criterios
        actual.getCriterios().addAll(datos.getCriterios());
        return repo.save(actual);
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rúbrica " + id + " no existe");
        }
        repo.deleteById(id);
    }
}