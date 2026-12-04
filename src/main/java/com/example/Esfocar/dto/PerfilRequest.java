package com.example.Esfocar.dto;

import java.util.List;

/** Datos editables de la ficha docente. Los campos null se ignoran (no se modifican). */
public record PerfilRequest(
    String nombre,
    String rango,
    String cargo,
    String reparticion,
    String departamentoAcademico,
    String especialidad,
    List<String> asignaturasImpartidas) {}
