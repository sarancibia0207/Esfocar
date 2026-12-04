package com.example.Esfocar.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(columnNames = "correo"))
@Getter @Setter @NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ingresa tu nombre")
    private String nombre;

    @NotBlank(message = "Ingresa tu correo")
    @Email(message = "Correo electrónico inválido")
    private String correo;

    // WRITE_ONLY: se acepta al registrar, pero NUNCA se devuelve en el JSON
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Ingresa una contraseña")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    private String rol = "DOCENTE";
    private String rango = "Capitán";
    private String cargo = "Instructor Jefe";
    private String rut;
    private String reparticion;
    private String departamentoAcademico;
    private String especialidad;
    private Integer anosServicio = 0;
    private String escalafon;

    // Cátedras que imparte el docente (la primera es la principal)
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> asignaturasImpartidas = new ArrayList<>();
}