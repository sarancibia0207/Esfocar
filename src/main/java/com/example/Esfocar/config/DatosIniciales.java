package com.example.Esfocar.config;

import com.example.Esfocar.model.Usuario;
import com.example.Esfocar.repository.UsuarioRepository;
import com.example.Esfocar.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioRepository repo;
    private final UsuarioService service;

    public DatosIniciales(UsuarioRepository repo, UsuarioService service) {
        this.repo = repo;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        if (!repo.existsByCorreo("demo@esfocar.cl")) {
            Usuario u = new Usuario();
            u.setNombre("Profesor Demo");
            u.setCorreo("demo@esfocar.cl");
            u.setPassword("Esfocar123");
            u.setRut("14.582.910-K");
            u.setReparticion("ESFOCAR - Grupo Santiago (Cerrillos)");
            u.setDepartamentoAcademico("Instrucción Policial y Doctrina");
            u.setEspecialidad("Control de Orden Público y Formación Doctrinaria");
            u.setAnosServicio(18);
            u.setEscalafon("Orden y Seguridad");
            u.setAsignaturasImpartidas(new java.util.ArrayList<>(java.util.List.of(
                "Procedimientos Policiales Básicos",
                "Derechos Humanos Aplicados a la Función Policial",
                "Uso Proporcional de la Fuerza y Tácticas",
                "Legislación Penal y Procesal")));
            service.registrar(u);
        }
    }
}