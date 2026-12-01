package com.example.esfocar.data

import com.example.esfocar.model.FeriadoDto
import java.time.LocalDate

/** Consume la API externa de feriados (Nager.Date) vía Retrofit. */
class FeriadosRepository(private val api: FeriadosApi = RetrofitClient.feriadosApi) {

    /**
     * Devuelve los próximos [cantidad] feriados a partir de [hoy].
     * Si en el año actual quedan menos, completa con el año siguiente.
     */
    suspend fun proximos(hoy: LocalDate, cantidad: Int = 3): List<FeriadoDto> {
        val resultado = mutableListOf<FeriadoDto>()
        for (anio in hoy.year..hoy.year + 1) {
            val futuros = api.feriados(anio)
                .filter { !LocalDate.parse(it.date).isBefore(hoy) }
                .sortedBy { it.date }
            resultado.addAll(futuros)
            if (resultado.size >= cantidad) break
        }
        return resultado.take(cantidad)
    }
}
