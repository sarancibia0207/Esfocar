# Esfocar – App móvil

Aplicación Android (Kotlin + Jetpack Compose) para la gestión y evaluación de documentos académicos de docentes de ESFOCAR. Se conecta a un **microservicio propio en Spring Boot** y consume una **API externa** de feriados de Chile.

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles
**Evaluación:** Parcial 4 – Encargo (avance del Examen Final Transversal)

---

## 1. Nombre del proyecto

**Esfocar** – Sistema de evaluación de documentos para docentes.

**Contexto del problema:** los docentes de ESFOCAR (Escuela de Formación de Carabineros) revisan trabajos de alumnos en formato digital (PDF, Word), los califican con notas de 1.0 a 7.0 y registran observaciones. Hoy ese proceso es manual y disperso. Esfocar centraliza la carga de documentos, la calificación por alumno, las observaciones y las rúbricas de evaluación en una sola aplicación, con los datos guardados en un servidor propio.

---

## 2. Integrantes

| Nombre | Rol principal | Usuario GitHub |
|---|---|---|
| Sofía Arancibia | Backend (Spring Boot) | [sarancibia0207](https://github.com/sarancibia0207) |
| Martín Sanchez | App móvil (Compose) | [MartisonicLuL](https://github.com/MartisonicLuL) |

**Sección / Docente:** 006D – Fabian Carvacho · **Equipo N°:** 1

| Recurso | Enlace |
|---|---|
| Repositorio de la app móvil (este) | https://github.com/sarancibia0207/Esfocar/tree/main |
| Repositorio del microservicio | https://github.com/sarancibia0207/Esfocar/tree/api |
| Tablero Trello | https://trello.com/invite/b/6ade422f61756da110af5683/ATTIa780c03f7445891daa063e76366b3ed4C8497A7E/esfocar |

---

## 3. Funcionalidades

| Módulo | Descripción |
|---|---|
| **Sesión** | Inicio de sesión y registro de docentes contra el microservicio (contraseñas cifradas con BCrypt en el servidor). |
| **Documentos (CRUD)** | Cargar un PDF/Word desde el dispositivo, listarlos, abrirlos, calificarlos y eliminarlos. Se guardan en el microservicio. |
| **Calificación** | Alumno, nota (1.00–7.00, validada en la app y en el servidor) y observación por documento. |
| **Rúbricas (CRUD)** | Crear, editar y eliminar rúbricas con sus criterios (nombre, indicador, puntaje y porcentaje; los porcentajes deben sumar 100%). |
| **Perfil docente** | Ver y editar la ficha del docente (se guarda en el servidor). La foto de perfil se guarda solo en el dispositivo. |
| **API externa** | Tarjeta "Próximos feriados (Chile)" en la pantalla de inicio. Si la API externa falla, el resto de la app sigue funcionando. |

**Navegación:** Login → Registro → pestañas principales *Inicio*, *Documentos*, *Calificar* (con acceso a *Rúbricas*) y *Perfil*.

---

## 4. Endpoints utilizados

### 4.1 Microservicio propio (Spring Boot)

URL base configurable en `gradle.properties` → `ESFOCAR_API_URL`. El detalle completo (JSON de ejemplo y códigos de error) está en el [README del microservicio](https://github.com/sarancibia0207/Esfocar/tree/api).

| Recurso | Método y ruta | Uso en la app |
|---|---|---|
| Usuarios | `POST /api/usuarios` | Registro |
| | `POST /api/usuarios/login` | Inicio de sesión |
| | `PUT /api/usuarios/{id}/perfil` | Editar ficha docente |
| Documentos | `GET /api/documentos?usuarioId=` | Listar documentos del docente |
| | `POST /api/documentos` | Cargar documento |
| | `PUT /api/documentos/{id}` | Guardar nota / observación |
| | `DELETE /api/documentos/{id}` | Eliminar documento |
| Rúbricas | `GET /api/rubricas` | Listar |
| | `POST /api/rubricas` | Crear |
| | `PUT /api/rubricas/{id}` | Editar |
| | `DELETE /api/rubricas/{id}` | Eliminar |

### 4.2 API externa

| Dato | Detalle |
|---|---|
| Nombre | Nager.Date – feriados públicos |
| URL base | https://date.nager.at/ |
| Endpoint usado | `GET /api/v3/PublicHolidays/{año}/CL` |
| Se consume con | Retrofit (`FeriadosApi` / `FeriadosRepository`) |
| Dónde se muestra | Pantalla de inicio, tarjeta "Próximos feriados (Chile)" |

La API externa usa su propio cliente Retrofit, por lo que no interfiere con los datos ni con las llamadas al microservicio propio.

---

## 5. Pasos para ejecutar

### Requisitos

- Android Studio (con emulador o celular físico, Android 13 / API 33 o superior)
- Java 17+ para levantar el microservicio
- Conexión a internet (API externa y primera sincronización de Gradle)

### Ejecución

1. **Levantar primero el microservicio** (ver [README del microservicio](https://github.com/sarancibia0207/Esfocar/tree/api)):
   ```bash
   git clone -b api https://github.com/sarancibia0207/Esfocar.git esfocar-api
   cd esfocar-api
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```
   Debe quedar disponible en `http://localhost:8080`.

2. **Abrir esta app** en Android Studio:
   ```bash
   git clone -b main https://github.com/sarancibia0207/Esfocar.git esfocar-app
   ```
   Luego *File > Open* y esperar la sincronización de Gradle.

3. **Revisar `ESFOCAR_API_URL`** en `gradle.properties`:

   | Dónde corre la app | Valor |
   |---|---|
   | Emulador de Android Studio | `http://10.0.2.2:8080/` |
   | Celular físico (misma WiFi) | `http://IP_DE_TU_PC:8080/` (IP con `ipconfig`; permitir el puerto 8080 en el firewall) |

4. Ejecutar con ▶ *Run* e iniciar sesión con el **usuario demo**:

   | Correo | Contraseña |
   |---|---|
   | `demo@esfocar.cl` | `Esfocar123` |

> La app necesita el microservicio encendido para iniciar sesión y trabajar con documentos y rúbricas. La API externa necesita internet.

### Pruebas unitarias

- Android Studio: clic derecho sobre `app/src/test` → *Run Tests* (o *Run with Coverage* para ver el porcentaje).
- Terminal: `./gradlew testDebugUnitTest`

Herramientas: **JUnit + MockK + kotlinx-coroutines-test**. Las pruebas cubren `EsfocarViewModel`, los repositorios (`UsuarioRepository`, `DocumentoRepository`, `RubricaRepository`, `FeriadosRepository`), el manejo de errores de la API y los mapeos de modelos. Los Composables (UI) no se incluyen en la cobertura de lógica.

| Archivo de pruebas | Qué valida |
|---|---|
| `EsfocarViewModelTest` | Lógica de sesión, documentos, notas, rúbricas y perfil |
| `RepositoriosTest` | Repositorios del microservicio |
| `FeriadosRepositoryTest` | Consumo de la API externa |
| `ApiErrorsYModelosTest` | Manejo de errores HTTP y modelos |

![Cobertura de pruebas](docs/cobertura.png)

---

## 6. APK firmado y llave `.jks`

| Elemento | Ubicación |
|---|---|
| APK firmado (release) | `app/release/app-release.apk` |
| Llave de firma | `esfocar-key.jks` (raíz del proyecto) |
| Configuración de firma | `app/build.gradle.kts` (bloque `signingConfigs`) y `gradle.properties` (`ESFOCAR_STORE_PASSWORD`, `ESFOCAR_KEY_ALIAS`, `ESFOCAR_KEY_PASSWORD`) |

![APK firmado](docs/apk-firmado.png)
![Llave jks](docs/jks.png)

### Cómo se generó el APK

1. Android Studio → **Build > Generate Signed App Bundle / APK** → **APK** → *Next*.
2. Seleccionar `esfocar-key.jks`, ingresar contraseñas y alias.
3. Elegir la variante **release** → *Create*. El archivo queda en `app/release/`.

Por línea de comandos: `./gradlew assembleRelease`. Verificar la firma con:
`apksigner verify --print-certs app/release/app-release.apk`

> Las claves de la llave se versionan en `gradle.properties` solo porque es un trabajo académico; en una app real no se suben al repositorio.

---

## 7. Planificación y trabajo en equipo

- **GitHub:** commits de ambos integrantes visibles en el historial de cada rama (`main` para la app, `api` para el microservicio).
- **Trello:** tablero con tareas distribuidas entre los dos integrantes (enlace en la sección 2).

![Tablero Trello](docs/trello.png)

---

## 8. Arquitectura

```
┌────────────────────┐   HTTP / JSON (Retrofit)   ┌─────────────────────────┐
│  App Android       │ ─────────────────────────▶ │  Microservicio          │
│  Compose           │                            │  Spring Boot            │
│  ViewModel         │ ◀───────────────────────── │  Controller → Service   │
│  Repository        │                            │  → Repository → H2      │
└────────────────────┘                            └─────────────────────────┘
          │ Retrofit
          ▼
┌────────────────────┐
│  API externa       │  (feriados de Chile)
│  Nager.Date        │
└────────────────────┘
```

```
app/src/main/java/com/example/esfocar/
├── MainActivity.kt        Pantallas Compose
├── data/                  EsfocarApi, FeriadosApi, RetrofitClient, repositorios, manejo de errores
├── model/                 Documento, Rubrica, Criterio, Usuario, DTOs
└── ui/theme/              Tema y EsfocarViewModel
```

| Capa | Tecnología |
|---|---|
| App móvil | Kotlin, Jetpack Compose, Material 3, ViewModel, Coroutines |
| Red | Retrofit 2 + Gson + OkHttp |
| Pruebas | JUnit, MockK, kotlinx-coroutines-test |
| Colaboración | GitHub y Trello |

---

## Notas

- El proyecto es un **avance** que será mejorado e integrado para el Examen Final Transversal (EFT).
- No se realizan cambios en el repositorio después de la fecha límite de entrega.
