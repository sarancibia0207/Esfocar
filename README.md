# Esfocar – Microservicio (API REST)

Microservicio REST en **Spring Boot** que da soporte a la app móvil Esfocar: gestión de usuarios docentes, documentos con calificación y rúbricas de evaluación.

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles
**Evaluación:** Parcial 4 – Encargo (avance del Examen Final Transversal)

---

## 1. Nombre del proyecto

**Esfocar** – Sistema de evaluación de documentos para docentes.

**Contexto del problema:** los docentes de ESFOCAR (Escuela de Formación de Carabineros) revisan trabajos de alumnos en formato digital (PDF, Word), los califican con notas de 1.0 a 7.0 y registran observaciones. Hoy ese proceso es manual y disperso. Esfocar centraliza la carga de documentos, la calificación por alumno, las observaciones y las rúbricas en una sola aplicación, con los datos guardados en un servidor propio. Este repositorio contiene la parte del servidor.

---

## 2. Integrantes

| Nombre | Rol principal | Usuario GitHub |
|---|---|---|
| Sofía Arancibia | Backend (Spring Boot) | [sarancibia0207](https://github.com/sarancibia0207) |
| Martín Sanchez | App móvil (Compose) | [MartisonicLuL](https://github.com/MartisonicLuL) |

**Sección / Docente:** 006D – Fabian Carvacho · **Equipo N°:** 1

| Recurso | Enlace |
|---|---|
| Repositorio del microservicio (este) | https://github.com/sarancibia0207/Esfocar/tree/api |
| Repositorio de la app móvil | https://github.com/sarancibia0207/Esfocar/tree/main |
| Tablero Trello | https://trello.com/invite/b/6ade422f61756da110af5683/ATTIa780c03f7445891daa063e76366b3ed4C8497A7E/esfocar |

---

## 3. Funcionalidades

- **Usuarios (docentes):** registro, inicio de sesión, consulta, actualización de la ficha docente y eliminación.
- **Seguridad básica:** contraseñas almacenadas con **BCrypt** y **nunca devueltas** en las respuestas JSON.
- **Documentos:** CRUD completo. Cada documento guarda alumno, nota, nota guardada y observación.
- **Validación de notas:** se rechazan notas fuera del rango 1.00 – 7.00 o con formato inválido.
- **Rúbricas:** CRUD completo con sus criterios (nombre, indicador, puntaje, porcentaje).
- **Validaciones de datos:** correo con formato válido, contraseña de mínimo 8 caracteres, campos obligatorios, correos y documentos duplicados.
- **Base de datos persistente en la nube:** PostgreSQL alojado en **Neon**. Las tablas se crean solas al iniciar (`ddl-auto=update`).
- **Usuario demo** creado automáticamente al iniciar el servidor.

**Uso desde la app móvil:** registro e inicio de sesión, carga y calificación de documentos, gestión de rúbricas y edición del perfil (ver [README de la app](https://github.com/sarancibia0207/Esfocar/tree/main)).

---

## 4. Endpoints utilizados

**URL base local:** `http://localhost:8080` · **URL base en la nube (Render):** `https://TU-SERVICIO.onrender.com`

### 4.1 Microservicio propio (Spring Boot)

#### Usuarios – `/api/usuarios`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/usuarios` | Lista todos los usuarios | 200 |
| GET | `/api/usuarios/{id}` | Obtiene un usuario | 200, 404 |
| POST | `/api/usuarios` | Registra un docente | 201, 400, 409 |
| POST | `/api/usuarios/login` | Inicia sesión | 200, 400, 401 |
| PUT | `/api/usuarios/{id}/perfil` | Actualiza la ficha docente. Los campos `null` no se modifican | 200, 404 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204, 404 |

```json
POST /api/usuarios
{ "nombre": "Ana Pérez", "correo": "ana@esfocar.cl", "password": "Clave12345" }
```

```json
POST /api/usuarios/login
{ "correo": "demo@esfocar.cl", "password": "Esfocar123" }
```

> La respuesta **no incluye** el campo `password`.

```json
PUT /api/usuarios/1/perfil
{
  "nombre": "Ana Pérez",
  "rango": "Capitán",
  "cargo": "Instructor Jefe",
  "reparticion": "ESFOCAR - Grupo Santiago",
  "departamentoAcademico": "Instrucción Policial y Doctrina",
  "especialidad": "Control de Orden Público",
  "asignaturasImpartidas": ["Procedimientos Policiales Básicos", "Legislación Penal y Procesal"]
}
```

#### Documentos – `/api/documentos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/documentos` | Lista documentos (opcional `?usuarioId=1`) | 200 |
| GET | `/api/documentos/{id}` | Obtiene un documento | 200, 404 |
| POST | `/api/documentos` | Crea un documento (único por `uri` + `usuarioId`) | 201, 400, 409 |
| PUT | `/api/documentos/{id}` | Actualiza alumno, nota, observación | 200, 400, 404 |
| DELETE | `/api/documentos/{id}` | Elimina un documento | 204, 404 |

```json
POST /api/documentos
{ "uri": "content://media/documents/1", "nombre": "Informe.pdf", "usuarioId": 1 }
```

```json
PUT /api/documentos/1
{ "alumno": "Juan Soto", "nota": "6,5", "notaGuardada": "6.50", "observacion": "Buen trabajo" }
```

#### Rúbricas – `/api/rubricas`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/rubricas` | Lista rúbricas | 200 |
| GET | `/api/rubricas/{id}` | Obtiene una rúbrica | 200, 404 |
| POST | `/api/rubricas` | Crea una rúbrica con sus criterios | 201, 400 |
| PUT | `/api/rubricas/{id}` | Actualiza nombre y criterios | 200, 400, 404 |
| DELETE | `/api/rubricas/{id}` | Elimina una rúbrica | 204, 404 |

```json
POST /api/rubricas
{
  "nombre": "Rúbrica Informe Final",
  "criterios": [
    { "nombre": "Ortografía", "indicador": "Sin faltas", "puntaje": 10, "porcentaje": 20 },
    { "nombre": "Contenido", "indicador": "Cubre todos los temas", "puntaje": 10, "porcentaje": 80 }
  ]
}
```

#### Códigos de error

| Código | Significado |
|---|---|
| 400 | Datos inválidos (campo obligatorio, correo mal escrito, nota fuera de rango). El JSON de error trae el detalle en `message` |
| 401 | Credenciales incorrectas |
| 404 | El recurso no existe |
| 409 | Duplicado (correo o documento ya registrado) |

### 4.2 API externa

La API externa **no se consume desde este microservicio**, sino directamente desde la app móvil con Retrofit.

| Dato | Detalle |
|---|---|
| Nombre | Nager.Date – feriados públicos |
| URL base | https://date.nager.at/ |
| Endpoint usado | `GET /api/v3/PublicHolidays/{año}/CL` |
| Dónde se muestra | App móvil, pantalla de inicio: tarjeta "Próximos feriados (Chile)" |

---

## 5. Pasos para ejecutar

### Requisitos

- **Java 17** o superior (`java -version`)
- Una base de datos **Neon** (PostgreSQL) creada en https://neon.tech (plan gratuito)
- No se necesita instalar Maven: el proyecto incluye `mvnw`

### 5.1 Configurar la base de datos (Neon)

La API lee las credenciales desde **variables de entorno** (no se suben a GitHub). Ver `.env.example`.

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://ep-xxxx.sa-east-1.aws.neon.tech/neondb?sslmode=require` |
| `DB_USER` | `neondb_owner` |
| `DB_PASSWORD` | *(contraseña entregada por Neon)* |

### 5.2 Ejecutar el microservicio

```bash
git clone -b api https://github.com/sarancibia0207/Esfocar.git esfocar-api
cd esfocar-api

# Mac / Linux
export DB_URL="jdbc:postgresql://..." DB_USER="..." DB_PASSWORD="..."
./mvnw spring-boot:run

# Windows (PowerShell)
$env:DB_URL="jdbc:postgresql://..."; $env:DB_USER="..."; $env:DB_PASSWORD="..."
.\mvnw.cmd spring-boot:run
```

El servidor queda en `http://localhost:8080`. Debe aparecer `Started EsfocarApplication`. Al iniciar crea las tablas en Neon y el usuario demo.

**Usuario demo** (se crea automáticamente):

| Correo | Contraseña |
|---|---|
| `demo@esfocar.cl` | `Esfocar123` |

### 5.3 Ejecutar las pruebas unitarias

```bash
./mvnw test          # Mac / Linux
mvnw.cmd test        # Windows
```

Resultado esperado: `BUILD SUCCESS` y `Failures: 0, Errors: 0`.

Herramientas: **JUnit 5, Mockito y MockMvc**, con base de datos H2 **en memoria** solo para tests (no afecta los datos reales de Neon; no requiere variables de entorno).

| Capa | Archivos de prueba |
|---|---|
| Servicios (Mockito) | `UsuarioServiceTest`, `DocumentoServiceTest`, `RubricaServiceTest` |
| Controladores (MockMvc) | `UsuarioControllerTest`, `UsuarioPerfilControllerTest`, `DocumentoControllerTest`, `RubricaControllerTest` |

### 5.4 Ver la base de datos

Entrar a https://console.neon.tech → proyecto → **Tables** (o **SQL Editor**) para ver `usuarios`, `documentos`, `rubricas`, `criterios` y `usuarios_asignaturas_impartidas`.

### 5.5 Despliegue en la nube y conexión de la app móvil

La app **nunca** se conecta directo a Neon: se conecta a esta API y la API a Neon (`App → API → Neon`). El repositorio incluye un `Dockerfile` para desplegar la API en Render con las 3 variables `DB_*`.

1. Con la API desplegada, poner su URL en `ESFOCAR_API_URL` (`gradle.properties` de la app), por ejemplo `https://TU-SERVICIO.onrender.com/`.
2. Para pruebas locales: emulador `http://10.0.2.2:8080/`; celular físico `http://IP_DE_TU_PC:8080/`.

Instrucciones completas en el [README de la app](https://github.com/sarancibia0207/Esfocar/tree/main).

---

## 6. APK firmado y llave `.jks`

El APK firmado y la llave se encuentran en el **repositorio de la app móvil** (rama `main`), ver su sección 6:

| Elemento | Ubicación |
|---|---|
| APK firmado | `app/release/app-release.apk` |
| Llave de firma | `esfocar-key.jks` |
| Configuración | `app/build.gradle.kts` (`signingConfigs`) |

---

## 7. Arquitectura

```
src/main/java/com/example/Esfocar/
├── config/        SeguridadConfig (BCrypt), DatosIniciales (usuario demo), ManejadorErrores (400 con mensaje)
├── controller/    UsuarioController, DocumentoController, RubricaController
├── dto/           LoginRequest, PerfilRequest
├── model/         Usuario, Documento, Rubrica, Criterio (entidades JPA)
├── repository/    Interfaces Spring Data JPA
└── service/       Lógica de negocio y validaciones

src/test/java/com/example/Esfocar/
├── controller/    Pruebas con MockMvc
└── service/       Pruebas con Mockito
```

Flujo: `App Android → (HTTP/JSON, Retrofit) → Controller → Service → Repository → Neon (PostgreSQL)`.

| Capa | Tecnología |
|---|---|
| Microservicio | Java 17, Spring Boot 4.2, Spring Data JPA, Bean Validation |
| Base de datos | PostgreSQL en Neon (H2 en memoria solo para pruebas) |
| Seguridad | BCrypt (`spring-security-crypto`) |
| Pruebas | JUnit 5, Mockito, MockMvc |
| Colaboración | GitHub y Trello |

---

## Notas

- El proyecto es un **avance** que será mejorado e integrado para el Examen Final Transversal (EFT).
- No se realizan cambios en el repositorio después de la fecha límite de entrega.
