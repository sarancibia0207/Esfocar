package com.example.esfocar.model

import android.net.Uri

/** Usuario que usa la interfaz. Se construye a partir de la respuesta de la API (UsuarioDto). */
data class Usuario(
    val id: Long = 0,
    val email: String = "",
    val nombre: String = "",
    val fotoUri: Uri? = null,                 // la foto es solo local, no se envía al servidor
    val rango: String = "",
    val cargo: String = "",
    val rut: String = "",
    val reparticion: String = "",
    val departamentoAcademico: String = "",
    val especialidad: String = "",
    val anosServicio: Int = 0,
    val escalafon: String = "",
    val asignaturasImpartidas: List<String> = emptyList()
) {
    val asignaturaPrincipal: String
        get() = asignaturasImpartidas.firstOrNull() ?: "Sin asignatura asignada"
}

fun UsuarioDto.toUsuario(fotoUri: Uri? = null) = Usuario(
    id = id ?: 0,
    email = correo,
    nombre = nombre,
    fotoUri = fotoUri,
    rango = rango.orEmpty(),
    cargo = cargo.orEmpty(),
    rut = rut.orEmpty(),
    reparticion = reparticion.orEmpty(),
    departamentoAcademico = departamentoAcademico.orEmpty(),
    especialidad = especialidad.orEmpty(),
    anosServicio = anosServicio ?: 0,
    escalafon = escalafon.orEmpty(),
    asignaturasImpartidas = asignaturasImpartidas.orEmpty()
)
