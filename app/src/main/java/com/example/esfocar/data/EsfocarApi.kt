package com.example.esfocar.data

import com.example.esfocar.model.Documento
import com.example.esfocar.model.FeriadoDto
import com.example.esfocar.model.LoginRequest
import com.example.esfocar.model.PerfilRequest
import com.example.esfocar.model.Rubrica
import com.example.esfocar.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Microservicio propio (Spring Boot). */
interface EsfocarApi {

    // ---- Usuarios ----
    @POST("api/usuarios")
    suspend fun registrar(@Body usuario: UsuarioDto): UsuarioDto

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): UsuarioDto

    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body perfil: PerfilRequest): UsuarioDto

    // ---- Documentos ----
    @GET("api/documentos")
    suspend fun documentos(@Query("usuarioId") usuarioId: Long): List<Documento>

    @POST("api/documentos")
    suspend fun crearDocumento(@Body documento: Documento): Documento

    @PUT("api/documentos/{id}")
    suspend fun actualizarDocumento(@Path("id") id: Long, @Body documento: Documento): Documento

    @DELETE("api/documentos/{id}")
    suspend fun eliminarDocumento(@Path("id") id: Long)

    // ---- Rúbricas ----
    @GET("api/rubricas")
    suspend fun rubricas(): List<Rubrica>

    @POST("api/rubricas")
    suspend fun crearRubrica(@Body rubrica: Rubrica): Rubrica

    @PUT("api/rubricas/{id}")
    suspend fun actualizarRubrica(@Path("id") id: Long, @Body rubrica: Rubrica): Rubrica

    @DELETE("api/rubricas/{id}")
    suspend fun eliminarRubrica(@Path("id") id: Long)
}

/** API externa: feriados públicos de Chile (https://date.nager.at). */
interface FeriadosApi {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<FeriadoDto>
}
