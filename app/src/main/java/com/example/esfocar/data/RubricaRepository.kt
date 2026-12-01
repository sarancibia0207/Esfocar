package com.example.esfocar.data

import com.example.esfocar.model.Rubrica

class RubricaRepository(private val api: EsfocarApi = RetrofitClient.esfocarApi) {

    suspend fun listar(): List<Rubrica> = api.rubricas()

    suspend fun crear(rubrica: Rubrica): Rubrica = api.crearRubrica(rubrica)

    suspend fun actualizar(id: Long, rubrica: Rubrica): Rubrica = api.actualizarRubrica(id, rubrica)

    suspend fun eliminar(id: Long) = api.eliminarRubrica(id)
}
