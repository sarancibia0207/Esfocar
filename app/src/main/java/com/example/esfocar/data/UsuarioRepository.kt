package com.example.esfocar.data

import com.example.esfocar.model.LoginRequest
import com.example.esfocar.model.PerfilRequest
import com.example.esfocar.model.UsuarioDto

class UsuarioRepository(private val api: EsfocarApi = RetrofitClient.esfocarApi) {

    // CREATE
    suspend fun registrar(nombre: String, correo: String, clave: String): UsuarioDto =
        api.registrar(UsuarioDto(nombre = nombre, correo = correo, password = clave))

    // READ (login)
    suspend fun login(correo: String, clave: String): UsuarioDto =
        api.login(LoginRequest(correo = correo, password = clave))

    // UPDATE
    suspend fun actualizarPerfil(id: Long, perfil: PerfilRequest): UsuarioDto =
        api.actualizarPerfil(id, perfil)
}
