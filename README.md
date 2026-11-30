# Esfocar

Aplicación móvil Android (Kotlin + Jetpack Compose) y microservicio REST (Spring Boot) para la gestión y evaluación de documentos académicos de docentes de ESFOCAR.

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles
**Evaluación:** Parcial 4 – Encargo (avance del Examen Final Transversal)

> ✏️ **COMPLETAR:** los campos marcados con este símbolo dependen de ustedes (nombres, enlaces, capturas).

---

## 1. Nombre del proyecto

**Esfocar** – Sistema de evaluación de documentos para docentes.

### Contexto del problema

Los docentes de ESFOCAR (Escuela de Formación de Carabineros) revisan trabajos de alumnos en formato digital (PDF, Word, etc.), los califican con notas de 1.0 a 7.0 y registran observaciones. Hoy ese proceso es manual y disperso. Esfocar centraliza la carga de documentos, la calificación por alumno, las observaciones y las rúbricas de evaluación en una sola aplicación, con los datos guardados en un servidor propio.

---

## 2. Integrantes

| Nombre | Rol principal | Usuario GitHub |
|---|---|---|
| ✏️ Nombre Apellido | ✏️ Ej: Backend (Spring Boot) | ✏️ @usuario |
| ✏️ Nombre Apellido | ✏️ Ej: App móvil (Compose) | ✏️ @usuario |

**Sección / Docente:** ✏️ COMPLETAR
**Equipo N°:** ✏️ COMPLETAR

### Repositorios y planificación

| Recurso | Enlace |
|---|---|
| Repositorio del microservicio (este) | ✏️ https://github.com/... |
| Repositorio de la app móvil | ✏️ https://github.com/... |
| Tablero Trello | ✏️ https://trello.com/b/... |

---

## 3. Funcionalidades

### Microservicio (este repositorio)

- **Usuarios (docentes):** registro, inicio de sesión, consulta, actualización de perfil docente y eliminación.
- **Seguridad básica:** contraseñas almacenadas con **BCrypt** (nunca en texto plano) y **nunca devueltas** en las respuestas JSON.
- **Documentos:** CRUD completo. Cada documento guarda alumno, nota, nota guardada y observación.
- **Validación de notas:** el servidor rechaza notas fuera del rango 1.00 – 7.00 o con formato inválido.
- **Rúbricas:** CRUD completo con sus criterios (nombre, indicador, puntaje, porcentaje).
- **Validaciones de datos:** correo con formato válido, contraseña de mínimo 8 caracteres, campos obligatorios, correos y documentos duplicados.
- **Base de datos persistente** H2 en archivo, con consola web para inspeccionarla.
- **Usuario demo** creado automáticamente al iniciar el servidor.

### App móvil

✏️ COMPLETAR según las pantallas de la app. Ejemplo:

- Inicio de sesión y registro de docentes.
- Carga de documentos desde el dispositivo.
- Ingreso de alumno, nota y observación por documento.
- Gestión de rúbricas y criterios.
- Perfil del docente.
- Consumo de API externa: ✏️ describir qué muestra y en qué pantalla.

---

## 4. Endpoints utilizados

**URL base del microservicio:** `http://localhost:8080`

### 4.1 Microservicio propio (Spring Boot)

#### Usuarios – `/api/usuarios`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/usuarios` | Lista todos los usuarios | 200 |
| GET | `/api/usuarios/{id}` | Obtiene un usuario | 200, 404 |
| POST | `/api/usuarios` | Registra un docente | 201, 400, 409 |
| POST | `/api/usuarios/login` | Inicia sesión | 200, 400, 401 |
| PUT | `/api/usuarios/{id}/perfil` | Actualiza especialidad y departamento | 200, 404 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204, 404 |

Ejemplo de registro:

```json
POST /api/usuarios
{
  "nombre": "Ana Pérez",
  "correo": "ana@esfocar.cl",
  "password": "Clave12345"
}
```

Ejemplo de login:

```json
POST /api/usuarios/login
{
  "correo": "demo@esfocar.cl",
  "password": "Esfocar123"
}
```

> La respuesta **no incluye** el campo `password`.

#### Documentos – `/api/documentos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/documentos` | Lista documentos (opcional `?usuarioId=1`) | 200 |
| GET | `/api/documentos/{id}` | Obtiene un documento | 200, 404 |
| POST | `/api/documentos` | Crea un documento | 201, 400, 409 |
| PUT | `/api/documentos/{id}` | Actualiza alumno, nota, observación | 200, 400, 404 |
| DELETE | `/api/documentos/{id}` | Elimina un documento | 204, 404 |

Ejemplo de creación:

```json
POST /api/documentos
{
  "uri": "content://media/documents/1",
  "nombre": "Informe.pdf"
}
```

Ejemplo de actualización:

```json
PUT /api/documentos/1
{
  "alumno": "Juan Soto",
  "nota": "6,5",
  "notaGuardada": "6.50",
  "observacion": "Buen trabajo"
}
```

#### Rúbricas – `/api/rubricas`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/rubricas` | Lista rúbricas | 200 |
| GET | `/api/rubricas/{id}` | Obtiene una rúbrica | 200, 404 |
| POST | `/api/rubricas` | Crea una rúbrica con sus criterios | 201, 400 |
| PUT | `/api/rubricas/{id}` | Actualiza nombre y criterios | 200, 400, 404 |
| DELETE | `/api/rubricas/{id}` | Elimina una rúbrica | 204, 404 |

Ejemplo:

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
| 400 | Datos inválidos (campo obligatorio, correo mal escrito, nota fuera de rango) |
| 401 | Credenciales incorrectas |
| 404 | El recurso no existe |
| 409 | Duplicado (correo o documento ya registrado) |

### 4.2 API externa

✏️ **COMPLETAR** con la API que consume la app. Plantilla:

| Dato | Detalle |
|---|---|
| Nombre | ✏️ Ej: API de feriados de Chile |
| URL base | ✏️ https://... |
| Endpoint usado | ✏️ `GET /...` |
| Se consume con | Retrofit |
| Dónde se muestra | ✏️ Pantalla de inicio / tarjeta de ... |

---

## 5. Pasos para ejecutar

### Requisitos

- **Java 17** o superior (`java -version`)
- Conexión a internet la primera vez (descarga dependencias)
- No necesitas instalar Maven: el proyecto incluye `mvnw`
- Para la app: Android Studio y un emulador o dispositivo físico

### 5.1 Ejecutar el microservicio

```bash
# 1. Clonar el repositorio
git clone ✏️ <URL_DEL_REPOSITORIO>
cd Esfocar

# 2. Ejecutar (Windows)
mvnw.cmd spring-boot:run

#    Ejecutar (Mac / Linux)
./mvnw spring-boot:run
```

El servidor queda disponible en `http://localhost:8080`. Debe aparecer en consola una línea con `Started EsfocarApplication`.

**Usuario demo** (se crea automáticamente):

| Correo | Contraseña |
|---|---|
| `demo@esfocar.cl` | `Esfocar123` |

### 5.2 Ejecutar las pruebas unitarias del microservicio

```bash
mvnw.cmd test          # Windows
./mvnw test            # Mac / Linux
```

Resultado esperado: `BUILD SUCCESS` y `Failures: 0, Errors: 0`.

Las pruebas usan Mockito y MockMvc, y una base de datos H2 **en memoria**, por lo que no afectan los datos reales.

### 5.3 Ver la base de datos

Con el servidor corriendo, abrir `http://localhost:8080/h2-console` e ingresar:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/esfocardb` |
| User Name | `sa` |
| Password | *(vacío)* |

> La BD se guarda en la carpeta `data/` (excluida de Git). Para reiniciarla desde cero, detén el servidor y borra esa carpeta.

### 5.4 Ejecutar la app móvil

1. Abrir el proyecto de la app en Android Studio.
2. Verificar la dirección del servidor en `RetrofitClient.kt`:

   | Dónde corre la app | Dirección |
   |---|---|
   | Emulador de Android Studio | `http://10.0.2.2:8080/` |
   | Celular físico (misma red WiFi) | `http://IP_DE_TU_PC:8080/` |

   Para conocer la IP de tu PC en Windows: `ipconfig` → "Dirección IPv4".
3. **Levantar primero el microservicio** (paso 5.1).
4. Ejecutar la app con ▶ *Run*.
5. Iniciar sesión con el usuario demo.

> En celular físico, permitir el puerto 8080 en el firewall de Windows y mantener PC y celular en la misma red.

### 5.5 Ejecutar las pruebas unitarias de la app

Desde Android Studio: clic derecho sobre `app/src/test` → *Run Tests* (o *Run with Coverage* para ver el porcentaje).

✏️ **COMPLETAR:** porcentaje de cobertura obtenido y captura.

---

## 6. APK firmado y llave `.jks`

| Elemento | Ubicación en el repositorio de la app |
|---|---|
| APK firmado (release) | ✏️ `app/release/app-release.apk` |
| Llave de firma | ✏️ `key-esfocar` (archivo `.jks`) |
| Configuración de firma | ✏️ `app/build.gradle.kts` (bloque `signingConfigs`) |

### Capturas

✏️ **COMPLETAR** con imágenes dentro de una carpeta `docs/` y enlazarlas así:

```markdown
![APK firmado](docs/apk-firmado.png)
![Llave jks](docs/jks.png)
```

### Cómo se generó el APK

1. Android Studio → **Build > Generate Signed App Bundle / APK**
2. Seleccionar **APK** → *Next*
3. Elegir la llave `.jks` (o crearla con *Create new...*), ingresar contraseñas y alias
4. Seleccionar la variante **release** → *Create*
5. El archivo queda en `app/release/`

---

## Arquitectura

```
┌────────────────────┐      HTTP / JSON      ┌─────────────────────────┐
│  App Android       │  ───────────────────▶ │  Microservicio          │
│  Kotlin + Compose  │       Retrofit        │  Spring Boot 4          │
│  ViewModel + Repo  │  ◀─────────────────── │  Controller → Service   │
└────────────────────┘                       │  → Repository → H2      │
          │                                  └─────────────────────────┘
          │ Retrofit
          ▼
┌────────────────────┐
│  API externa       │
└────────────────────┘
```

### Estructura del microservicio

```
src/main/java/com/example/Esfocar/
├── config/        SeguridadConfig (BCrypt), DatosIniciales (usuario demo)
├── controller/    UsuarioController, DocumentoController, RubricaController
├── dto/           LoginRequest, PerfilRequest
├── model/         Usuario, Documento, Rubrica, Criterio (entidades JPA)
├── repository/    Interfaces Spring Data JPA
└── service/       Lógica de negocio y validaciones

src/test/java/com/example/Esfocar/
├── controller/    Pruebas con MockMvc
└── service/       Pruebas con Mockito
```

### Tecnologías

| Capa | Tecnología |
|---|---|
| Microservicio | Java 17, Spring Boot 4.2, Spring Data JPA, Bean Validation |
| Base de datos | H2 (modo archivo) |
| Seguridad | BCrypt (`spring-security-crypto`) |
| Pruebas backend | JUnit 5, Mockito, MockMvc |
| App móvil | Kotlin, Jetpack Compose, Retrofit, Coroutines |
| Pruebas app | JUnit, MockK, kotlinx-coroutines-test |
| Colaboración | GitHub y Trello |

---

## Notas

- El proyecto es un **avance** que será mejorado e integrado para el Examen Final Transversal (EFT).
- No se realizan cambios en el repositorio después de la fecha límite de entrega.
