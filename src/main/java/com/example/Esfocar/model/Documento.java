package com.example.Esfocar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "documentos")
@Getter @Setter @NoArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La uri es obligatoria")
    @Column(length = 1000)
    private String uri;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String alumno = "";
    private String nota = "";
    private String notaGuardada = "";

    @Column(length = 2000)
    private String observacion = "";

    private Long usuarioId; // profesor dueño del documento (opcional)
}
