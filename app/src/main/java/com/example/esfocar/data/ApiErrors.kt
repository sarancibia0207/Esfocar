package com.example.esfocar.data

import com.example.esfocar.model.ErrorApi
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/**
 * Convierte cualquier excepción de red en un texto para mostrar al usuario.
 * La API devuelve errores como {"status":409,"message":"El correo ya existe",...}.
 */
fun Throwable.mensajeApi(): String = when (this) {
    is HttpException -> {
        val cuerpo = runCatching { response()?.errorBody()?.string() }.getOrNull()
        val mensaje = runCatching { Gson().fromJson(cuerpo, ErrorApi::class.java)?.message }.getOrNull()
        if (mensaje.isNullOrBlank()) "Error del servidor (${code()})." else mensaje
    }
    is IOException -> "No se pudo conectar con el servidor. Verifica que esté encendido y la red."
    else -> message ?: "Ocurrió un error inesperado."
}
