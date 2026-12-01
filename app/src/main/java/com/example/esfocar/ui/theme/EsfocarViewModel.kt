package com.example.esfocar.ui.theme

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.esfocar.data.DocumentoRepository
import com.example.esfocar.data.FeriadosRepository
import com.example.esfocar.data.RubricaRepository
import com.example.esfocar.data.UsuarioRepository
import com.example.esfocar.data.mensajeApi
import com.example.esfocar.model.Criterio
import com.example.esfocar.model.CriterioForm
import com.example.esfocar.model.Documento
import com.example.esfocar.model.FeriadoDto
import com.example.esfocar.model.PerfilRequest
import com.example.esfocar.model.Rubrica
import com.example.esfocar.model.Usuario
import com.example.esfocar.model.UsuarioDto
import com.example.esfocar.model.toUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.math.abs

class EsfocarViewModel(
    private val documentoRepo: DocumentoRepository = DocumentoRepository(),
    private val usuarioRepo: UsuarioRepository = UsuarioRepository(),
    private val rubricaRepo: RubricaRepository = RubricaRepository(),
    private val feriadosRepo: FeriadosRepository = FeriadosRepository()
) : ViewModel() {

    // ---- Estado de la interfaz ----
    var pantalla by mutableStateOf("login")
    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var clave by mutableStateOf("")
    var confirmarClave by mutableStateOf("")
    var profesor by mutableStateOf("")
    var mensaje by mutableStateOf("")
    var cargando by mutableStateOf(false)
        private set

    // ---- Datos que vienen del microservicio ----
    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var documentos by mutableStateOf<List<Documento>>(emptyList())
        private set
    var rubricas by mutableStateOf<List<Rubrica>>(emptyList())
        private set

    // ---- Datos de la API externa (feriados) ----
    var feriados by mutableStateOf<List<FeriadoDto>>(emptyList())
        private set
    var errorFeriados by mutableStateOf<String?>(null)
        private set

    private var operacionesActivas = 0

    /** Ejecuta una llamada a la red mostrando "cargando" y convirtiendo errores en [mensaje]. */
    private fun lanzar(bloque: suspend () -> Unit) {
        viewModelScope.launch {
            operacionesActivas++
            cargando = true
            try {
                bloque()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = e.mensajeApi()
            } finally {
                operacionesActivas--
                cargando = operacionesActivas > 0
            }
        }
    }

    // =====================================================================
    // USUARIOS (login / registro / perfil) -> /api/usuarios
    // =====================================================================
    fun iniciarSesion() {
        if (correo.isBlank() || clave.isBlank()) {
            mensaje = "Completa todos los campos."
            return
        }
        lanzar {
            val dto = usuarioRepo.login(correo.trim().lowercase(), clave)
            abrirSesion(dto)
        }
    }

    fun registrarProfesor() {
        val email = correo.trim().lowercase()
        when {
            nombre.isBlank() -> mensaje = "Ingresa tu nombre."
            !EMAIL_REGEX.matches(email) -> mensaje = "Correo electrónico inválido."
            clave.length < 8 -> mensaje = "Su contraseña debe tener al menos 8 caracteres."
            clave != confirmarClave -> mensaje = "Las contraseñas no coinciden."
            else -> lanzar {
                val dto = usuarioRepo.registrar(nombre.trim(), email, clave)
                nombre = ""
                abrirSesion(dto)
                mensaje = "Profesor registrado."
            }
        }
    }

    private fun abrirSesion(dto: UsuarioDto) {
        usuario = dto.toUsuario()
        profesor = dto.nombre
        correo = dto.correo
        clave = ""
        confirmarClave = ""
        mensaje = ""
        pantalla = "inicio"
        cargarDatos()
    }

    fun cerrarSesion() {
        usuario = null
        documentos = emptyList()
        rubricas = emptyList()
        feriados = emptyList()
        errorFeriados = null
        profesor = ""
        correo = ""
        clave = ""
        confirmarClave = ""
        mensaje = "Sesión cerrada."
        pantalla = "login"
    }

    fun cambiarFoto(uri: Uri) {
        usuario = usuario?.copy(fotoUri = uri)
    }

    fun guardarPerfil(editado: Usuario) {
        val actual = usuario ?: return
        lanzar {
            val dto = usuarioRepo.actualizarPerfil(
                actual.id,
                PerfilRequest(
                    nombre = editado.nombre,
                    rango = editado.rango,
                    cargo = editado.cargo,
                    reparticion = editado.reparticion,
                    departamentoAcademico = editado.departamentoAcademico,
                    especialidad = editado.especialidad,
                    asignaturasImpartidas = editado.asignaturasImpartidas
                )
            )
            usuario = dto.toUsuario(fotoUri = actual.fotoUri)
            profesor = dto.nombre
            mensaje = "Ficha docente actualizada correctamente."
        }
    }

    // =====================================================================
    // CARGA INICIAL (tras iniciar sesión)
    // =====================================================================
    fun cargarDatos() {
        cargarDocumentos()
        cargarRubricas()
        cargarFeriados()
    }

    // =====================================================================
    // DOCUMENTOS -> /api/documentos
    // =====================================================================
    fun cargarDocumentos() {
        val idUsuario = usuario?.id ?: return
        lanzar { documentos = documentoRepo.listar(idUsuario) }
    }

    fun cargarDocumento(uri: Uri, nombreArchivo: String) =
        cargarDocumentoPorUri(uri.toString(), nombreArchivo)

    fun cargarDocumentoPorUri(uriTexto: String, nombreArchivo: String) {
        val idUsuario = usuario?.id
        lanzar {
            val creado = documentoRepo.crear(
                Documento(uri = uriTexto, nombre = nombreArchivo, usuarioId = idUsuario)
            )
            documentos = documentos + creado
            mensaje = "Documento cargado."
        }
    }

    /** Edición local mientras el usuario escribe (no llama a la red). */
    fun actualizarCamposDocumento(id: Long, alumno: String, nota: String) {
        documentos = documentos.map { if (it.id == id) it.copy(alumno = alumno, nota = nota) else it }
    }

    /** Edición local mientras el usuario escribe (no llama a la red). */
    fun actualizarObservacion(id: Long, observacion: String) {
        documentos = documentos.map { if (it.id == id) it.copy(observacion = observacion) else it }
    }

    fun guardarNota(doc: Documento) {
        val alumno = doc.alumno.trim()
        val entrada = doc.nota.trim().replace(',', '.')
        val notaValida = entrada.matches(Regex("""\d+(\.\d{1,2})?"""))
        val notaBD = if (notaValida) entrada.toBigDecimalOrNull() else null

        when {
            alumno.isBlank() -> mensaje = "Ingresa el nombre del alumno."
            notaBD == null -> mensaje = "Ingresa una nota con máximo 2 decimales."
            notaBD < BigDecimal("1.00") || notaBD > BigDecimal("7.00") ->
                mensaje = "La nota debe estar entre 1.00 y 7.00."
            else -> {
                val notaTexto = notaBD.setScale(2).toPlainString()
                lanzar {
                    val guardado = documentoRepo.actualizar(
                        doc.id, doc.copy(alumno = alumno, notaGuardada = notaTexto)
                    )
                    reemplazarDocumento(guardado)
                    mensaje = "Nota $notaTexto registrada para $alumno."
                }
            }
        }
    }

    fun guardarObservacion(doc: Documento) {
        lanzar {
            val guardado = documentoRepo.actualizar(doc.id, doc)
            reemplazarDocumento(guardado)
            mensaje = "Observación guardada."
        }
    }

    fun eliminarDocumento(id: Long) {
        lanzar {
            documentoRepo.eliminar(id)
            documentos = documentos.filterNot { it.id == id }
            mensaje = "Documento quitado de la lista."
        }
    }

    private fun reemplazarDocumento(nuevo: Documento) {
        documentos = documentos.map { if (it.id == nuevo.id) nuevo else it }
    }

    // =====================================================================
    // RÚBRICAS -> /api/rubricas
    // =====================================================================
    fun cargarRubricas() {
        lanzar { rubricas = rubricaRepo.listar() }
    }

    /**
     * Crea (id = 0) o actualiza (id > 0) una rúbrica. [onExito] se llama solo si el
     * servidor guardó los datos, para que la pantalla cierre el formulario.
     */
    fun guardarRubrica(
        id: Long,
        nombre: String,
        criterios: List<CriterioForm>,
        onExito: () -> Unit = {}
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isBlank()) {
            mensaje = "Ingresa el nombre de la rúbrica."
            return
        }
        if (criterios.isEmpty()) {
            mensaje = "Agrega al menos un criterio."
            return
        }

        val lista = mutableListOf<Criterio>()
        for ((i, c) in criterios.withIndex()) {
            val numero = i + 1
            val puntaje = c.puntaje.trim().replace(',', '.').toDoubleOrNull()
            val porcentaje = c.porcentaje.trim().replace(',', '.').toDoubleOrNull()
            when {
                c.nombre.isBlank() -> { mensaje = "El criterio $numero necesita nombre."; return }
                puntaje == null || puntaje <= 0.0 -> { mensaje = "El puntaje del criterio $numero no es válido."; return }
                porcentaje == null || porcentaje < 0.0 || porcentaje > 100.0 -> {
                    mensaje = "El porcentaje del criterio $numero debe estar entre 0 y 100."
                    return
                }
            }
            lista += Criterio(
                nombre = c.nombre.trim(),
                indicador = c.indicador.trim(),
                puntaje = puntaje!!,
                porcentaje = porcentaje!!
            )
        }
        if (abs(lista.sumOf { it.porcentaje } - 100.0) > 0.01) {
            mensaje = "Los porcentajes de los criterios deben sumar 100%."
            return
        }

        lanzar {
            val rubrica = Rubrica(id = id, nombre = nombreLimpio, criterios = lista)
            if (id == 0L) {
                val creada = rubricaRepo.crear(rubrica)
                rubricas = rubricas + creada
                mensaje = "Rúbrica creada."
            } else {
                val actualizada = rubricaRepo.actualizar(id, rubrica)
                rubricas = rubricas.map { if (it.id == id) actualizada else it }
                mensaje = "Rúbrica actualizada."
            }
            onExito()
        }
    }

    fun eliminarRubrica(id: Long) {
        lanzar {
            rubricaRepo.eliminar(id)
            rubricas = rubricas.filterNot { it.id == id }
            mensaje = "Rúbrica eliminada."
        }
    }

    // =====================================================================
    // API EXTERNA: feriados de Chile (Nager.Date). Falla de forma independiente:
    // si no hay internet, el resto de la app (microservicio propio) sigue funcionando.
    // =====================================================================
    fun cargarFeriados() {
        viewModelScope.launch {
            try {
                feriados = feriadosRepo.proximos(LocalDate.now())
                errorFeriados = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFeriados = "No se pudo cargar el calendario de feriados."
            }
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
