# Esfocar – App móvil

Aplicación móvil Android (Kotlin + Jetpack Compose) que consume un microservicio propio en Spring Boot y una API externa, para la gestión y evaluación de documentos académicos de docentes de ESFOCAR.

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles
**Evaluación:** Parcial 4 – Encargo (avance del Examen Final Transversal)

## 1. Nombre del proyecto

**Esfocar** – Sistema de evaluación de documentos para docentes.

**Contexto:** los docentes de ESFOCAR revisan trabajos de alumnos en formato digital (PDF, Word), los califican con notas de 1.0 a 7.0 y registran observaciones. Hoy ese proceso es manual y disperso. Esfocar centraliza la carga de documentos, la calificación por alumno, las observaciones y las rúbricas de evaluación en una sola aplicación, con los datos guardados en un servidor propio.

## 2. Integrantes

| Nombre | Rol principal | Usuario GitHub |
|---|---|---|
| Sofía Arancibia | Backend (Spring Boot) | sarancibia0207 |
| Martín Sanchez | App móvil (Compose) | MartisonicLuL |

**Sección / Docente:** 006D Fabian Carvacho · **Equipo N°:** 1

| Recurso | Enlace |
|---|---|
| Repositorio de la app móvil | ✏️ https://github.com/... |
| Repositorio del microservicio | ✏️ https://github.com/... |
| Tablero Trello | ✏️ https://trello.com/b/... |

## 3. Funcionalidades

- **Inicio de sesión y registro** de docentes contra el microservicio (contraseñas con BCrypt en el servidor).
- **Documentos (CRUD):** cargar un PDF/Word desde el dispositivo, listarlos, abrirlos, calificarlos y eliminarlos. Se guardan en el microservicio.
- **Calificación:** alumno, nota (1.00–7.00, validada en app y servidor) y observación por documento.
- **Rúbricas (CRUD):** crear, editar y eliminar rúbricas con sus criterios (nombre, indicador, puntaje y porcentaje; los porcentajes deben sumar 100%).
- **Perfil docente:** ver y editar la ficha (se guarda en el servidor). La foto de perfil se guarda solo en el dispositivo.
- **API externa:** tarjeta "Próximos feriados (Chile)" en la pantalla de inicio. Si la API externa falla, el resto de la app sigue funcionando.

## 4. Endpoints utilizados

### 4.1 Microservicio propio (Spring Boot)

URL base configurable en `gradle.properties` → `ESFOCAR_API_URL`.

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

El detalle completo (JSON de ejemplo y códigos de error) está en el README del repositorio del microservicio.

### 4.2 API externa

| Dato | Detalle |
|---|---|
| Nombre | Nager.Date – feriados públicos |
| URL base | https://date.nager.at/ |
| Endpoint usado | `GET /api/v3/PublicHolidays/{año}/CL` |
| Se consume con | Retrofit (`FeriadosApi`) |
| Dónde se muestra | Pantalla de inicio, tarjeta "Próximos feriados (Chile)" |

## 5. Pasos para ejecutar

1. **Levantar el microservicio** (Java 17+): en el repo del microservicio ejecutar `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Debe quedar en `http://localhost:8080`.
2. Abrir este proyecto en **Android Studio** y sincronizar Gradle.
3. Revisar `ESFOCAR_API_URL` en `gradle.properties`:

   | Dónde corre la app | Valor |
   |---|---|
   | Emulador de Android Studio | `http://10.0.2.2:8080/` |
   | Celular físico (misma WiFi) | `http://IP_DE_TU_PC:8080/` (IP con `ipconfig`; permitir el puerto 8080 en el firewall) |

4. Ejecutar la app con ▶ *Run* e iniciar sesión con el usuario demo:
   `demo@esfocar.cl` / `Esfocar123`.

> La app necesita el microservicio encendido para iniciar sesión y trabajar con documentos y rúbricas. Para la API externa necesita internet.

### Pruebas unitarias

Desde Android Studio: clic derecho sobre `app/src/test` → *Run Tests* (o *Run with Coverage* para ver el porcentaje). También: `./gradlew testDebugUnitTest`.

Las pruebas (JUnit + MockK + kotlinx-coroutines-test) cubren `EsfocarViewModel`, los repositorios, el consumo de la API externa, el manejo de errores y los mapeos de modelos. Los Composables (UI) no se incluyen en la cobertura de lógica.

✏️ Captura de cobertura: `docs/cobertura.png`

## 6. APK firmado y llave `.jks`

| Elemento | Ubicación |
|---|---|
| APK firmado (release) | `app/release/app-release.apk` |
| Llave de firma | `esfocar-key.jks` (raíz del proyecto) |
| Configuración de firma | `app/build.gradle.kts` (bloque `signingConfigs`) y `gradle.properties` (`ESFOCAR_STORE_PASSWORD`, `ESFOCAR_KEY_ALIAS`, `ESFOCAR_KEY_PASSWORD`) |

Generar el APK: `./gradlew assembleRelease` (o *Build > Generate Signed App Bundle / APK*). Verificar la firma: `apksigner verify --print-certs app/release/app-release.apk`.

✏️ Capturas: `docs/apk-firmado.png` y `docs/jks.png`

```markdown
![APK firmado](docs/apk-firmado.png)
![Llave jks](docs/jks.png)
```

## Arquitectura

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

## Notas

- El proyecto es un **avance** que será mejorado e integrado para el Examen Final Transversal (EFT).
- No se realizan cambios en el repositorio después de la fecha límite de entrega.
