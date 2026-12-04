package com.example.Esfocar.service;

import com.example.Esfocar.model.Documento;
import com.example.Esfocar.repository.DocumentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class DocumentoService {

    private final DocumentoRepository repo;

    public DocumentoService(DocumentoRepository repo) { this.repo = repo; }

    public List<Documento> listar(Long usuarioId) {
        return usuarioId == null ? repo.findAll() : repo.findByUsuarioId(usuarioId);
    }

    public Documento obtener(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento " + id + " no existe"));
    }

    public Documento crear(Documento d) {
        if (repo.existsByUriAndUsuarioId(d.getUri(), d.getUsuarioId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El documento ya está en la lista");
        }
        d.setId(null);
        return repo.save(d);
    }

    public Documento actualizar(Long id, Documento datos) {
        validarNota(datos.getNotaGuardada());
        Documento actual = obtener(id);
        actual.setAlumno(datos.getAlumno() == null ? "" : datos.getAlumno());
        actual.setNota(datos.getNota() == null ? "" : datos.getNota());
        actual.setNotaGuardada(datos.getNotaGuardada() == null ? "" : datos.getNotaGuardada());
        actual.setObservacion(datos.getObservacion() == null ? "" : datos.getObservacion());
        return repo.save(actual);
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento " + id + " no existe");
        }
        repo.deleteById(id);
    }

    // Misma regla que tu app: nota entre 1.00 y 7.00
    private void validarNota(String nota) {
        if (nota == null || nota.isBlank()) return;
        BigDecimal valor;
        try {
            valor = new BigDecimal(nota.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nota no es un número válido");
        }
        if (valor.compareTo(BigDecimal.ONE) < 0 || valor.compareTo(new BigDecimal("7")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La nota debe estar entre 1.00 y 7.00");
        }
    }
}