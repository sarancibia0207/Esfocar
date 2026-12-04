package com.example.Esfocar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "criterios")
@Getter @Setter @NoArgsConstructor
public class Criterio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El criterio necesita nombre")
    private String nombre;
    private String indicador;
    private Double puntaje = 10.0;
    private Double porcentaje = 0.0;
}
