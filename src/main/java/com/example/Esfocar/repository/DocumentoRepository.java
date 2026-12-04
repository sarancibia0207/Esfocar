package com.example.Esfocar.repository;

import com.example.Esfocar.model.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findByUsuarioId(Long usuarioId);
    boolean existsByUri(String uri);
    boolean existsByUriAndUsuarioId(String uri, Long usuarioId);
}