package com.example.esfocar

import android.net.Uri
import com.example.esfocar.data.DocumentoRepository
import com.example.esfocar.data.FeriadosRepository
import com.example.esfocar.data.RubricaRepository
import com.example.esfocar.data.UsuarioRepository
import com.example.esfocar.model.CriterioForm
import com.example.esfocar.model.Documento
import com.example.esfocar.model.FeriadoDto
import com.example.esfocar.model.Rubrica
import com.example.esfocar.model.Usuario
import com.example.esfocar.model.UsuarioDto
import com.example.esfocar.ui.theme.EsfocarViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EsfocarViewModelTest {

    private val docRepo = mockk<DocumentoRepository>()
    private val userRepo = mockk<UsuarioRepository>()
    private val rubRepo = mockk<RubricaRepository>()
    private val fecRepo = mockk<FeriadosRepository>()

    private val dtoDemo = UsuarioDto(
        id = 1, nombre = "Profesor Demo", correo = "demo@esfocar.cl",
        rango = "Capitán", cargo = "Instructor Jefe",
        asignaturasImpartidas = listOf("Ramo A", "Ramo B")
    )

    private fun httpError(codigo: Int, json: String) =
        HttpException(Response.error<Any>(codigo, json.toResponseBody("application/json".toMediaType())))

    private fun nuevoVm() = EsfocarViewModel(docRepo, userRepo, rubRepo, fecRepo)

    /** ViewModel con sesión iniciada como el usuario demo. */
    private fun vmConSesion(): EsfocarViewModel {
        coEvery { userRepo.login("demo@esfocar.cl", "Esfocar123") } returns dtoDemo
        val vm = nuevoVm()
        vm.correo = "demo@esfocar.cl"
        vm.clave = "Esfocar123"
        vm.iniciarSesion()
        return vm
    }

    private fun doc(id: Long = 10, alumno: String = "", nota: String = "") =
        Documento(id = id, uri = "content://doc/$id", nombre = "Informe$id.pdf",
            alumno = alumno, nota = nota, usuarioId = 1)

    private fun criterioForm(nombre: String = "Contenido", puntaje: String = "10", porcentaje: String = "100") =
        CriterioForm(nombre = nombre, indicador = "Indicador", puntaje = puntaje, porcentaje = porcentaje)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { docRepo.listar(any()) } returns emptyList()
        coEvery { rubRepo.listar() } returns emptyList()
        coEvery { fecRepo.proximos(any(), any()) } returns emptyList()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ------------------------------------------------------------------ LOGIN
    @Test
    fun `login con campos vacios muestra aviso y no llama a la API`() {
        val vm = nuevoVm()
        vm.iniciarSesion()
        assertEquals("Completa todos los campos.", vm.mensaje)
        assertEquals("login", vm.pantalla)
        coVerify(exactly = 0) { userRepo.login(any(), any()) }
    }

    @Test
    fun `login correcto abre la sesion y carga documentos rubricas y feriados`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        coEvery { rubRepo.listar() } returns listOf(Rubrica(id = 1, nombre = "R1"))
        coEvery { fecRepo.proximos(any(), any()) } returns
            listOf(FeriadoDto("2026-12-08", "Inmaculada Concepción", "Immaculate Conception"))

        val vm = vmConSesion()

        assertEquals("inicio", vm.pantalla)
        assertEquals("Profesor Demo", vm.profesor)
        assertEquals(1L, vm.usuario?.id)
        assertEquals("", vm.clave)
        assertEquals(1, vm.documentos.size)
        assertEquals(1, vm.rubricas.size)
        assertEquals(1, vm.feriados.size)
        assertNull(vm.errorFeriados)
        assertFalse(vm.cargando)
    }

    @Test
    fun `login con clave incorrecta muestra el mensaje del servidor`() {
        coEvery { userRepo.login(any(), any()) } throws
            httpError(401, """{"status":401,"message":"Datos incorrectos"}""")
        val vm = nuevoVm()
        vm.correo = "demo@esfocar.cl"
        vm.clave = "mala"
        vm.iniciarSesion()

        assertEquals("Datos incorrectos", vm.mensaje)
        assertEquals("login", vm.pantalla)
        assertNull(vm.usuario)
    }

    @Test
    fun `login sin conexion avisa que no se pudo conectar`() {
        coEvery { userRepo.login(any(), any()) } throws IOException("sin red")
        val vm = nuevoVm()
        vm.correo = "demo@esfocar.cl"
        vm.clave = "Esfocar123"
        vm.iniciarSesion()
        assertTrue(vm.mensaje.startsWith("No se pudo conectar"))
        assertFalse(vm.cargando)
    }

    // --------------------------------------------------------------- REGISTRO
    @Test
    fun `registro valida cada campo antes de llamar a la API`() {
        val vm = nuevoVm()

        vm.registrarProfesor()
        assertEquals("Ingresa tu nombre.", vm.mensaje)

        vm.nombre = "Ana"; vm.correo = "correo-malo"
        vm.registrarProfesor()
        assertEquals("Correo electrónico inválido.", vm.mensaje)

        vm.correo = "ana@esfocar.cl"; vm.clave = "corta"
        vm.registrarProfesor()
        assertEquals("Su contraseña debe tener al menos 8 caracteres.", vm.mensaje)

        vm.clave = "Clave12345"; vm.confirmarClave = "otra"
        vm.registrarProfesor()
        assertEquals("Las contraseñas no coinciden.", vm.mensaje)

        coVerify(exactly = 0) { userRepo.registrar(any(), any(), any()) }
    }

    @Test
    fun `registro correcto inicia sesion`() {
        coEvery { userRepo.registrar("Ana", "ana@esfocar.cl", "Clave12345") } returns
            UsuarioDto(id = 2, nombre = "Ana", correo = "ana@esfocar.cl")
        val vm = nuevoVm()
        vm.nombre = "Ana"; vm.correo = " Ana@Esfocar.cl "; vm.clave = "Clave12345"; vm.confirmarClave = "Clave12345"
        vm.registrarProfesor()

        assertEquals("inicio", vm.pantalla)
        assertEquals("Profesor registrado.", vm.mensaje)
        assertEquals(2L, vm.usuario?.id)
        assertEquals("", vm.nombre)
    }

    @Test
    fun `registro con correo duplicado muestra el error 409 del servidor`() {
        coEvery { userRepo.registrar(any(), any(), any()) } throws
            httpError(409, """{"status":409,"message":"El correo ya existe"}""")
        val vm = nuevoVm()
        vm.nombre = "Ana"; vm.correo = "ana@esfocar.cl"; vm.clave = "Clave12345"; vm.confirmarClave = "Clave12345"
        vm.registrarProfesor()

        assertEquals("El correo ya existe", vm.mensaje)
        assertEquals("login", vm.pantalla)
    }

    // ----------------------------------------------------------------- SESION
    @Test
    fun `cerrar sesion limpia los datos y vuelve al login`() {
        coEvery { docRepo.listar(1) } returns listOf(doc())
        val vm = vmConSesion()
        vm.cerrarSesion()

        assertEquals("login", vm.pantalla)
        assertNull(vm.usuario)
        assertTrue(vm.documentos.isEmpty())
        assertTrue(vm.rubricas.isEmpty())
        assertEquals("", vm.profesor)
        assertEquals("Sesión cerrada.", vm.mensaje)
    }

    // ----------------------------------------------------------------- PERFIL
    @Test
    fun `guardar perfil actualiza el usuario con la respuesta del servidor`() {
        val vm = vmConSesion()
        val editado = vm.usuario!!.copy(nombre = "Nuevo Nombre", especialidad = "Doctrina")
        coEvery { userRepo.actualizarPerfil(1, any()) } returns
            dtoDemo.copy(nombre = "Nuevo Nombre", especialidad = "Doctrina")

        vm.guardarPerfil(editado)

        assertEquals("Nuevo Nombre", vm.usuario?.nombre)
        assertEquals("Doctrina", vm.usuario?.especialidad)
        assertEquals("Nuevo Nombre", vm.profesor)
        assertEquals("Ficha docente actualizada correctamente.", vm.mensaje)
    }

    @Test
    fun `guardar perfil sin sesion no llama a la API`() {
        val vm = nuevoVm()
        vm.guardarPerfil(Usuario(nombre = "X"))
        coVerify(exactly = 0) { userRepo.actualizarPerfil(any(), any()) }
    }

    @Test
    fun `cambiar foto la guarda solo en el usuario local`() {
        val vm = vmConSesion()
        val uri = mockk<Uri>()
        vm.cambiarFoto(uri)
        assertEquals(uri, vm.usuario?.fotoUri)
    }

    @Test
    fun `cambiar foto sin sesion no hace nada`() {
        val vm = nuevoVm()
        vm.cambiarFoto(mockk<Uri>())
        assertNull(vm.usuario)
    }

    // -------------------------------------------------------------- DOCUMENTOS
    @Test
    fun `cargar documento lo crea en el servidor con el id del usuario`() {
        val vm = vmConSesion()
        coEvery { docRepo.crear(any()) } returns doc(10)

        vm.cargarDocumentoPorUri("content://doc/10", "Informe10.pdf")

        assertEquals(1, vm.documentos.size)
        assertEquals("Documento cargado.", vm.mensaje)
        coVerify { docRepo.crear(match { it.usuarioId == 1L && it.uri == "content://doc/10" }) }
    }

    @Test
    fun `cargar documento duplicado muestra el aviso del servidor`() {
        val vm = vmConSesion()
        coEvery { docRepo.crear(any()) } throws
            httpError(409, """{"status":409,"message":"El documento ya está en la lista"}""")

        vm.cargarDocumentoPorUri("content://doc/10", "Informe10.pdf")

        assertTrue(vm.documentos.isEmpty())
        assertEquals("El documento ya está en la lista", vm.mensaje)
    }

    @Test
    fun `editar alumno nota y observacion es local y no llama a la API`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10), doc(11))
        val vm = vmConSesion()

        vm.actualizarCamposDocumento(10, "Juan Soto", "6,5")
        vm.actualizarObservacion(10, "Buen trabajo")

        val editado = vm.documentos.first { it.id == 10L }
        assertEquals("Juan Soto", editado.alumno)
        assertEquals("6,5", editado.nota)
        assertEquals("Buen trabajo", editado.observacion)
        assertEquals("", vm.documentos.first { it.id == 11L }.alumno)
        coVerify(exactly = 0) { docRepo.actualizar(any(), any()) }
    }

    @Test
    fun `guardar nota valida envia la nota con dos decimales`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        val vm = vmConSesion()
        vm.actualizarCamposDocumento(10, "Juan Soto", "6,5")
        coEvery { docRepo.actualizar(10, any()) } answers { secondArg() }

        vm.guardarNota(vm.documentos.first())

        coVerify { docRepo.actualizar(10, match { it.notaGuardada == "6.50" && it.alumno == "Juan Soto" }) }
        assertEquals("6.50", vm.documentos.first().notaGuardada)
        assertEquals("Nota 6.50 registrada para Juan Soto.", vm.mensaje)
    }

    @Test
    fun `guardar nota sin alumno muestra aviso`() {
        val vm = vmConSesion()
        vm.guardarNota(doc(10, alumno = " ", nota = "6.0"))
        assertEquals("Ingresa el nombre del alumno.", vm.mensaje)
        coVerify(exactly = 0) { docRepo.actualizar(any(), any()) }
    }

    @Test
    fun `guardar nota con formato invalido muestra aviso`() {
        val vm = vmConSesion()
        vm.guardarNota(doc(10, alumno = "Juan", nota = "abc"))
        assertEquals("Ingresa una nota con máximo 2 decimales.", vm.mensaje)
        vm.guardarNota(doc(10, alumno = "Juan", nota = "6.555"))
        assertEquals("Ingresa una nota con máximo 2 decimales.", vm.mensaje)
    }

    @Test
    fun `guardar nota fuera de rango muestra aviso`() {
        val vm = vmConSesion()
        vm.guardarNota(doc(10, alumno = "Juan", nota = "7.5"))
        assertEquals("La nota debe estar entre 1.00 y 7.00.", vm.mensaje)
        vm.guardarNota(doc(10, alumno = "Juan", nota = "0.5"))
        assertEquals("La nota debe estar entre 1.00 y 7.00.", vm.mensaje)
        coVerify(exactly = 0) { docRepo.actualizar(any(), any()) }
    }

    @Test
    fun `guardar nota con error del servidor muestra el mensaje`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        val vm = vmConSesion()
        coEvery { docRepo.actualizar(10, any()) } throws
            httpError(400, """{"status":400,"message":"La nota debe estar entre 1.00 y 7.00"}""")
        vm.guardarNota(doc(10, alumno = "Juan", nota = "6.0"))
        assertEquals("La nota debe estar entre 1.00 y 7.00", vm.mensaje)
    }

    @Test
    fun `guardar observacion actualiza el documento en el servidor`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        val vm = vmConSesion()
        vm.actualizarObservacion(10, "Falta bibliografía")
        coEvery { docRepo.actualizar(10, any()) } answers { secondArg() }

        vm.guardarObservacion(vm.documentos.first())

        assertEquals("Observación guardada.", vm.mensaje)
        assertEquals("Falta bibliografía", vm.documentos.first().observacion)
    }

    @Test
    fun `eliminar documento lo quita de la lista tras confirmar el servidor`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10), doc(11))
        val vm = vmConSesion()
        coEvery { docRepo.eliminar(10) } returns Unit

        vm.eliminarDocumento(10)

        assertEquals(listOf(11L), vm.documentos.map { it.id })
        assertEquals("Documento quitado de la lista.", vm.mensaje)
    }

    @Test
    fun `eliminar documento que falla en el servidor lo mantiene en la lista`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        val vm = vmConSesion()
        coEvery { docRepo.eliminar(10) } throws httpError(404, """{"message":"Documento 10 no existe"}""")

        vm.eliminarDocumento(10)

        assertEquals(1, vm.documentos.size)
        assertEquals("Documento 10 no existe", vm.mensaje)
    }

    @Test
    fun `cargar documentos sin sesion no llama a la API`() {
        val vm = nuevoVm()
        vm.cargarDocumentos()
        coVerify(exactly = 0) { docRepo.listar(any()) }
    }

    // ---------------------------------------------------------------- RUBRICAS
    @Test
    fun `crear rubrica valida la envia y cierra el formulario`() {
        val vm = vmConSesion()
        coEvery { rubRepo.crear(any()) } returns Rubrica(id = 7, nombre = "Informe Final")
        var cerrado = false

        vm.guardarRubrica(0, " Informe Final ", listOf(criterioForm(porcentaje = "100"))) { cerrado = true }

        assertTrue(cerrado)
        assertEquals(listOf(7L), vm.rubricas.map { it.id })
        assertEquals("Rúbrica creada.", vm.mensaje)
        coVerify { rubRepo.crear(match { it.nombre == "Informe Final" && it.criterios.size == 1 }) }
    }

    @Test
    fun `editar rubrica llama a actualizar y reemplaza la existente`() {
        coEvery { rubRepo.listar() } returns listOf(Rubrica(id = 7, nombre = "Vieja"))
        val vm = vmConSesion()
        coEvery { rubRepo.actualizar(7, any()) } returns Rubrica(id = 7, nombre = "Nueva")

        vm.guardarRubrica(7, "Nueva", listOf(criterioForm(puntaje = "10,5", porcentaje = "100")))

        assertEquals("Nueva", vm.rubricas.single().nombre)
        assertEquals("Rúbrica actualizada.", vm.mensaje)
        coVerify { rubRepo.actualizar(7, match { it.criterios.first().puntaje == 10.5 }) }
    }

    @Test
    fun `rubrica sin nombre o sin criterios no se envia`() {
        val vm = vmConSesion()
        vm.guardarRubrica(0, "  ", listOf(criterioForm()))
        assertEquals("Ingresa el nombre de la rúbrica.", vm.mensaje)
        vm.guardarRubrica(0, "R", emptyList())
        assertEquals("Agrega al menos un criterio.", vm.mensaje)
        coVerify(exactly = 0) { rubRepo.crear(any()) }
    }

    @Test
    fun `rubrica con criterios invalidos muestra el aviso correspondiente`() {
        val vm = vmConSesion()

        vm.guardarRubrica(0, "R", listOf(criterioForm(nombre = " ")))
        assertEquals("El criterio 1 necesita nombre.", vm.mensaje)

        vm.guardarRubrica(0, "R", listOf(criterioForm(puntaje = "abc")))
        assertEquals("El puntaje del criterio 1 no es válido.", vm.mensaje)

        vm.guardarRubrica(0, "R", listOf(criterioForm(puntaje = "0")))
        assertEquals("El puntaje del criterio 1 no es válido.", vm.mensaje)

        vm.guardarRubrica(0, "R", listOf(criterioForm(porcentaje = "150")))
        assertEquals("El porcentaje del criterio 1 debe estar entre 0 y 100.", vm.mensaje)

        vm.guardarRubrica(0, "R", listOf(criterioForm(porcentaje = "")))
        assertEquals("El porcentaje del criterio 1 debe estar entre 0 y 100.", vm.mensaje)

        vm.guardarRubrica(0, "R", listOf(criterioForm(porcentaje = "20"), criterioForm(nombre = "B", porcentaje = "50")))
        assertEquals("Los porcentajes de los criterios deben sumar 100%.", vm.mensaje)

        coVerify(exactly = 0) { rubRepo.crear(any()) }
    }

    @Test
    fun `rubrica con dos criterios que suman 100 se acepta`() {
        val vm = vmConSesion()
        coEvery { rubRepo.crear(any()) } returns Rubrica(id = 3, nombre = "R")
        vm.guardarRubrica(0, "R", listOf(criterioForm(porcentaje = "20"), criterioForm(nombre = "B", porcentaje = "80")))
        assertEquals(1, vm.rubricas.size)
    }

    @Test
    fun `si el servidor rechaza la rubrica no se cierra el formulario`() {
        val vm = vmConSesion()
        coEvery { rubRepo.crear(any()) } throws httpError(400, """{"message":"La rúbrica necesita nombre"}""")
        var cerrado = false
        vm.guardarRubrica(0, "R", listOf(criterioForm())) { cerrado = true }
        assertFalse(cerrado)
        assertEquals("La rúbrica necesita nombre", vm.mensaje)
    }

    @Test
    fun `eliminar rubrica la quita de la lista`() {
        coEvery { rubRepo.listar() } returns listOf(Rubrica(id = 1, nombre = "A"), Rubrica(id = 2, nombre = "B"))
        val vm = vmConSesion()
        coEvery { rubRepo.eliminar(1) } returns Unit

        vm.eliminarRubrica(1)

        assertEquals(listOf(2L), vm.rubricas.map { it.id })
        assertEquals("Rúbrica eliminada.", vm.mensaje)
    }

    // ---------------------------------------------------------------- FERIADOS
    @Test
    fun `si la API externa falla el resto de la app sigue funcionando`() {
        coEvery { docRepo.listar(1) } returns listOf(doc(10))
        coEvery { fecRepo.proximos(any(), any()) } throws IOException("sin internet")

        val vm = vmConSesion()

        assertEquals("inicio", vm.pantalla)
        assertEquals(1, vm.documentos.size)
        assertNotNull(vm.errorFeriados)
        assertTrue(vm.feriados.isEmpty())
        assertEquals("", vm.mensaje)          // el fallo de feriados no abre diálogos
    }

    @Test
    fun `reintentar feriados limpia el error`() {
        coEvery { fecRepo.proximos(any(), any()) } throws IOException()
        val vm = vmConSesion()
        assertNotNull(vm.errorFeriados)

        coEvery { fecRepo.proximos(any(), any()) } returns
            listOf(FeriadoDto("2026-12-25", "Navidad", "Christmas Day"))
        vm.cargarFeriados()

        assertNull(vm.errorFeriados)
        assertEquals("Navidad", vm.feriados.single().localName)
    }
}
