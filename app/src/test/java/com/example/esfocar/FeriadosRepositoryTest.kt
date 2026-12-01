package com.example.esfocar

import com.example.esfocar.data.FeriadosApi
import com.example.esfocar.data.FeriadosRepository
import com.example.esfocar.model.FeriadoDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FeriadosRepositoryTest {

    private val api = mockk<FeriadosApi>()

    private fun f(fecha: String, nombre: String = "Feriado $fecha") = FeriadoDto(fecha, nombre, nombre)

    @Test
    fun `filtra los feriados pasados y los ordena por fecha`() = runTest {
        coEvery { api.feriados(2026) } returns listOf(
            f("2026-12-25"), f("2026-01-01"), f("2026-12-08"), f("2026-12-31")
        )
        val r = FeriadosRepository(api).proximos(LocalDate.of(2026, 11, 30), cantidad = 3)

        assertEquals(listOf("2026-12-08", "2026-12-25", "2026-12-31"), r.map { it.date })
        coVerify(exactly = 0) { api.feriados(2027) }
    }

    @Test
    fun `si quedan pocos en el anio completa con el siguiente`() = runTest {
        coEvery { api.feriados(2026) } returns listOf(f("2026-01-01"), f("2026-12-08"), f("2026-12-25"))
        coEvery { api.feriados(2027) } returns listOf(f("2027-01-01"), f("2027-04-02"))

        val r = FeriadosRepository(api).proximos(LocalDate.of(2026, 11, 30), cantidad = 3)

        assertEquals(listOf("2026-12-08", "2026-12-25", "2027-01-01"), r.map { it.date })
    }

    @Test
    fun `incluye el feriado de hoy`() = runTest {
        coEvery { api.feriados(2026) } returns listOf(f("2026-05-01"), f("2026-05-21"), f("2026-06-21"), f("2026-06-29"))
        val r = FeriadosRepository(api).proximos(LocalDate.of(2026, 5, 1), cantidad = 2)
        assertEquals(listOf("2026-05-01", "2026-05-21"), r.map { it.date })
    }

    @Test
    fun `devuelve lo que haya si ni siquiera el anio siguiente alcanza`() = runTest {
        coEvery { api.feriados(2026) } returns listOf(f("2026-12-25"))
        coEvery { api.feriados(2027) } returns emptyList()
        val r = FeriadosRepository(api).proximos(LocalDate.of(2026, 12, 1), cantidad = 3)
        assertEquals(1, r.size)
    }
}
