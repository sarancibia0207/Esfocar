package com.example.esfocar

import com.example.esfocar.data.DocumentoRepository
import com.example.esfocar.data.EsfocarApi
import com.example.esfocar.data.RubricaRepository
import com.example.esfocar.data.UsuarioRepository
import com.example.esfocar.model.Documento
import com.example.esfocar.model.LoginRequest
import com.example.esfocar.model.PerfilRequest
import com.example.esfocar.model.Rubrica
import com.example.esfocar.model.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RepositoriosTest {

    private val api = mockk<EsfocarApi>()

    // ---- Usuarios ----
    @Test
    fun `login envia correo y clave a la API`() = runTest {
        coEvery { api.login(LoginRequest("a@b.cl", "Clave12345")) } returns UsuarioDto(id = 1, nombre = "Ana")
        val r = UsuarioRepository(api).login("a@b.cl", "Clave12345")
        assertEquals(1L, r.id)
    }

    @Test
    fun `registrar envia nombre correo y password`() = runTest {
        coEvery { api.registrar(any()) } returns UsuarioDto(id = 2, nombre = "Ana", correo = "a@b.cl")
        UsuarioRepository(api).registrar("Ana", "a@b.cl", "Clave12345")
        coVerify {
            api.registrar(match { it.nombre == "Ana" && it.correo == "a@b.cl" && it.password == "Clave12345" })
        }
    }

    @Test
    fun `actualizar perfil usa el id del usuario`() = runTest {
        val perfil = PerfilRequest("Ana", null, null, null, null, "Doctrina", listOf("Ramo A"))
        coEvery { api.actualizarPerfil(5, perfil) } returns UsuarioDto(id = 5, especialidad = "Doctrina")
        assertEquals("Doctrina", UsuarioRepository(api).actualizarPerfil(5, perfil).especialidad)
    }

    // ---- Documentos ----
    @Test
    fun `listar documentos filtra por usuario`() = runTest {
        coEvery { api.documentos(1) } returns listOf(Documento(id = 1, uri = "u", nombre = "n"))
        assertEquals(1, DocumentoRepository(api).listar(1).size)
    }

    @Test
    fun `crear actualizar y eliminar documento delegan en la API`() = runTest {
        val d = Documento(uri = "u", nombre = "n")
        coEvery { api.crearDocumento(d) } returns d.copy(id = 9)
        coEvery { api.actualizarDocumento(9, any()) } returns d.copy(id = 9, alumno = "Juan")
        coEvery { api.eliminarDocumento(9) } returns Unit

        val repo = DocumentoRepository(api)
        assertEquals(9L, repo.crear(d).id)
        assertEquals("Juan", repo.actualizar(9, d.copy(alumno = "Juan")).alumno)
        repo.eliminar(9)
        coVerify { api.eliminarDocumento(9) }
    }

    // ---- Rúbricas ----
    @Test
    fun `crud de rubricas delega en la API`() = runTest {
        val r = Rubrica(nombre = "R")
        coEvery { api.rubricas() } returns listOf(r)
        coEvery { api.crearRubrica(r) } returns r.copy(id = 4)
        coEvery { api.actualizarRubrica(4, any()) } returns r.copy(id = 4, nombre = "Editada")
        coEvery { api.eliminarRubrica(4) } returns Unit

        val repo = RubricaRepository(api)
        assertEquals(1, repo.listar().size)
        assertEquals(4L, repo.crear(r).id)
        assertEquals("Editada", repo.actualizar(4, r.copy(nombre = "Editada")).nombre)
        repo.eliminar(4)
        coVerify { api.eliminarRubrica(4) }
    }
}
