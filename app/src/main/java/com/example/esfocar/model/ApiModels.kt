package com.example.esfocar.model

/** Usuario tal como lo envía/recibe la API (/api/usuarios). */
data class UsuarioDto(
    val id: Long? = null,
    val nombre: String = "",
    val correo: String = "",
    val password: String? = null,          // solo se envía al registrar; la API nunca lo devuelve
    val rol: String? = null,
    val rango: String? = null,
    val cargo: String? = null,
    val rut: String? = null,
    val reparticion: String? = null,
    val departamentoAcademico: String? = null,
    val especialidad: String? = null,
    val anosServicio: Int? = null,
    val escalafon: String? = null,
    val asignaturasImpartidas: List<String>? = null
)

data class LoginRequest(val correo: String, val password: String)

data class PerfilRequest(
    val nombre: String?,
    val rango: String?,
    val cargo: String?,
    val reparticion: String?,
    val departamentoAcademico: String?,
    val especialidad: String?,
    val asignaturasImpartidas: List<String>?
)

/** Feriado devuelto por la API externa Nager.Date. */
data class FeriadoDto(
    val date: String,        // "2026-12-08"
    val localName: String,   // "Inmaculada Concepción"
    val name: String         // "Immaculate Conception"
)

/** Cuerpo de error de la API: {"status":409,"message":"El correo ya existe",...} */
data class ErrorApi(val message: String? = null)
