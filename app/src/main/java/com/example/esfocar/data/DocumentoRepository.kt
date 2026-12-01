package com.example.esfocar.data

import com.example.esfocar.model.Documento

class DocumentoRepository(private val api: EsfocarApi = RetrofitClient.esfocarApi) {

    // READ
    suspend fun listar(usuarioId: Long): List<Documento> = api.documentos(usuarioId)

    // CREATE
    suspend fun crear(documento: Documento): Documento = api.crearDocumento(documento)

    // UPDATE
    suspend fun actualizar(id: Long, documento: Documento): Documento =
        api.actualizarDocumento(id, documento)

    // DELETE
    suspend fun eliminar(id: Long) = api.eliminarDocumento(id)
}
