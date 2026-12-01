package com.example.esfocar.model

/**
 * Modelos que viajan al microservicio Spring Boot. Los nombres de los campos
 * coinciden EXACTAMENTE con el JSON de la API (Gson los mapea por nombre).
 *
 * - id = 0 significa "aún no existe en el servidor" (la API ignora el id al crear).
 * - uri se guarda como texto (uri.toString()); se convierte con Uri.parse() al abrir el archivo.
 */
data class Documento(
    val id: Long = 0,
    val uri: String,
    val nombre: String,
    val alumno: String = "",
    val nota: String = "",
    val notaGuardada: String = "",
    val observacion: String = "",
    val usuarioId: Long? = null
)

data class Criterio(
    val id: Long? = null,
    val nombre: String = "",
    val indicador: String? = "",
    val puntaje: Double = 10.0,
    val porcentaje: Double = 0.0
)

data class Rubrica(
    val id: Long = 0,
    val nombre: String,
    val criterios: List<Criterio> = emptyList()
)

/** Fila editable de un criterio en el formulario de rúbricas (todo como texto). */
data class CriterioForm(
    val nombre: String = "",
    val indicador: String = "",
    val puntaje: String = "10",
    val porcentaje: String = ""
)

fun Criterio.toForm() = CriterioForm(
    nombre = nombre,
    indicador = indicador.orEmpty(),
    puntaje = puntaje.formatear(),
    porcentaje = porcentaje.formatear()
)

private fun Double.formatear(): String =
    if (this % 1.0 == 0.0) this.toLong().toString() else this.toString()
