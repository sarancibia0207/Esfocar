package com.example.esfocar

import com.example.esfocar.data.mensajeApi
import com.example.esfocar.model.Criterio
import com.example.esfocar.model.UsuarioDto
import com.example.esfocar.model.toForm
import com.example.esfocar.model.toUsuario
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ApiErrorsYModelosTest {

    private fun http(codigo: Int, cuerpo: String) =
        HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))

    // ---- mensajeApi ----
    @Test
    fun `http con message usa el texto del servidor`() {
        assertEquals("El correo ya existe", http(409, """{"status":409,"message":"El correo ya existe"}""").mensajeApi())
    }

    @Test
    fun `http sin message usa un texto generico con el codigo`() {
        assertEquals("Error del servidor (500).", http(500, """{"status":500}""").mensajeApi())
    }

    @Test
    fun `http con cuerpo que no es json usa el texto generico`() {
        assertEquals("Error del servidor (502).", http(502, "<html>Bad gateway</html>").mensajeApi())
    }

    @Test
    fun `io exception indica problema de conexion`() {
        assertTrue(IOException().mensajeApi().startsWith("No se pudo conectar"))
    }

    @Test
    fun `otras excepciones usan su mensaje o un texto por defecto`() {
        assertEquals("boom", IllegalStateException("boom").mensajeApi())
        assertEquals("Ocurrió un error inesperado.", RuntimeException().mensajeApi())
    }

    // ---- mapeos de modelos ----
    @Test
    fun `usuarioDto con nulos se convierte a usuario con valores vacios`() {
        val u = UsuarioDto(id = null, nombre = "Ana", correo = "a@b.cl").toUsuario()
        assertEquals(0L, u.id)
        assertEquals("a@b.cl", u.email)
        assertEquals("", u.rut)
        assertEquals(0, u.anosServicio)
        assertTrue(u.asignaturasImpartidas.isEmpty())
        assertEquals("Sin asignatura asignada", u.asignaturaPrincipal)
    }

    @Test
    fun `usuarioDto completo conserva sus datos y la asignatura principal es la primera`() {
        val u = UsuarioDto(
            id = 3, nombre = "Ana", correo = "a@b.cl", rango = "Capitán", cargo = "Jefe",
            rut = "1-9", reparticion = "Sede", departamentoAcademico = "Dpto",
            especialidad = "Esp", anosServicio = 18, escalafon = "Orden",
            asignaturasImpartidas = listOf("Ramo A", "Ramo B")
        ).toUsuario()
        assertEquals(3L, u.id)
        assertEquals("Capitán", u.rango)
        assertEquals(18, u.anosServicio)
        assertEquals("Ramo A", u.asignaturaPrincipal)
    }

    @Test
    fun `criterio a formulario muestra enteros sin decimales`() {
        val f = Criterio(nombre = "A", indicador = "Ind", puntaje = 10.0, porcentaje = 12.5).toForm()
        assertEquals("10", f.puntaje)
        assertEquals("12.5", f.porcentaje)
        assertEquals("Ind", f.indicador)
    }

    @Test
    fun `criterio con indicador nulo no rompe la conversion`() {
        assertEquals("", Criterio(nombre = "A", indicador = null).toForm().indicador)
    }
}
