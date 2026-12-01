package com.example.esfocar

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.ImageDecoder
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.esfocar.model.CriterioForm
import com.example.esfocar.model.Rubrica
import com.example.esfocar.model.Usuario
import com.example.esfocar.model.toForm
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.esfocar.ui.theme.EsfocarTheme
import com.example.esfocar.ui.theme.EsfocarViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val viewModel: EsfocarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EsfocarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EsfocarApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun EsfocarApp(vm: EsfocarViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pestanasPrincipales = listOf("inicio", "documentos", "calificar", "perfil")
    val pagerState = rememberPagerState(
        initialPage = pestanasPrincipales.indexOf(vm.pantalla).coerceAtLeast(0),
        pageCount = { pestanasPrincipales.size }
    )

    // Perfil docente: viene del microservicio (se carga al iniciar sesión)
    val perfilDocente: Usuario = vm.usuario ?: Usuario(email = vm.correo, nombre = vm.profesor)
    var mostrarDialogoEditar by remember { mutableStateOf(false) }

    // Cuando deslizas el dedo en el carrusel -> actualiza la pestaña activa
    LaunchedEffect(pagerState.currentPage) {
        if (vm.pantalla in pestanasPrincipales) {
            val nuevaPantalla = pestanasPrincipales[pagerState.currentPage]
            if (vm.pantalla != nuevaPantalla) {
                vm.mensaje = ""
                vm.pantalla = nuevaPantalla
            }
        }
    }

    // Cuando tocas un botón del menú inferior -> desliza el carrusel a esa pantalla
    LaunchedEffect(vm.pantalla) {
        val indice = pestanasPrincipales.indexOf(vm.pantalla)
        if (indice != -1 && pagerState.currentPage != indice) {
            pagerState.animateScrollToPage(indice)
        }
    }

    val selectorDocumentos = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}

            val nombreArchivo = context.contentResolver.query(
                uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                } else null
            } ?: "Documento"

            vm.cargarDocumento(uri, nombreArchivo)
        }
    }

    val selectorFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.cambiarFoto(uri)
            vm.mensaje = "Foto de perfil actualizada."
        }
    }

    Scaffold(
        topBar = {
            if (vm.pantalla != "login" && vm.pantalla != "registro") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_escuela_carabineros),
                        contentDescription = "Logo Escuela de Carabineros",
                        modifier = Modifier.size(54.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column {
                        Text(
                            text = "ESFOCAR",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Gestión docente")
                    }
                }
            }
        },
        bottomBar = {
            if (vm.pantalla != "login" && vm.pantalla != "registro") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = {
                        vm.mensaje = ""
                        vm.pantalla = "inicio"
                        scope.launch { pagerState.animateScrollToPage(0) }
                    }) {
                        Text(
                            "Inicio",
                            fontWeight = if (vm.pantalla == "inicio") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    TextButton(onClick = {
                        vm.mensaje = ""
                        vm.pantalla = "documentos"
                        scope.launch { pagerState.animateScrollToPage(1) }
                    }) {
                        Text(
                            "Documentos",
                            fontWeight = if (vm.pantalla == "documentos" || vm.pantalla == "visualizar_cargas") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    TextButton(onClick = {
                        vm.mensaje = ""
                        vm.pantalla = "calificar"
                        scope.launch { pagerState.animateScrollToPage(2) }
                    }) {
                        Text(
                            "Calificar",
                            fontWeight = if (vm.pantalla == "calificar" || vm.pantalla == "rubricas") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    TextButton(onClick = {
                        vm.mensaje = ""
                        vm.pantalla = "perfil"
                        scope.launch { pagerState.animateScrollToPage(3) }
                    }) {
                        Text(
                            "Perfil",
                            fontWeight = if (vm.pantalla == "perfil") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (vm.cargando) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
            }

            if (vm.mensaje.isNotBlank()) {
                AlertDialog(
                    onDismissRequest = { vm.mensaje = "" },
                    title = {
                        Text(
                            text = "Aviso",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = vm.mensaje,
                            fontSize = 16.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { vm.mensaje = "" }
                        ) {
                            Text("Aceptar")
                        }
                    }
                )
            }

            if (mostrarDialogoEditar) {
                DialogoEditarPerfilDocente(
                    usuario = perfilDocente,
                    onDismiss = { mostrarDialogoEditar = false },
                    onGuardar = { usuarioEditado ->
                        vm.guardarPerfil(usuarioEditado)   // PUT /api/usuarios/{id}/perfil
                        mostrarDialogoEditar = false
                    }
                )
            }

            if (vm.pantalla in pestanasPrincipales) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pagina ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (pestanasPrincipales[pagina]) {
                            "inicio" -> {
                                Text("Panel del profesor", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Bienvenido/a, ${vm.profesor}",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.carabineros),
                                        contentDescription = "Imagen de la institución",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Documentos cargados:", fontWeight = FontWeight.Medium)
                                        Text(
                                            text = "${vm.documentos.size}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                TarjetaFeriados(
                                    feriados = vm.feriados,
                                    error = vm.errorFeriados,
                                    onReintentar = { vm.cargarFeriados() }
                                )
                            }

                            "documentos" -> {
                                Text("Documentos de evaluación", fontSize = 24.sp, fontWeight = FontWeight.Bold)

                                Button(
                                    onClick = {
                                        selectorDocumentos.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "application/msword",
                                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cargar documento")
                                }

                                OutlinedButton(
                                    onClick = { vm.pantalla = "visualizar_cargas" },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Visualizar cargas")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (vm.documentos.isEmpty()) {
                                        "Aún no has cargado documentos."
                                    } else {
                                        "Total de documentos listos para visualizar: ${vm.documentos.size}"
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            "calificar" -> {
                                Text("Calificar alumnos", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                OutlinedButton(
                                    onClick = { vm.pantalla = "rubricas" },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Gestionar rúbricas")
                                }
                                if (vm.documentos.isEmpty()) Text("No hay documentos cargados.")

                                vm.documentos.forEach { doc ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(doc.nombre, fontWeight = FontWeight.Bold)

                                            Campo(
                                                doc.alumno,
                                                { vm.actualizarCamposDocumento(doc.id, it, doc.nota) },
                                                "Nombre del alumno"
                                            )
                                            Campo(
                                                doc.nota,
                                                { vm.actualizarCamposDocumento(doc.id, doc.alumno, it) },
                                                "Nota (ej. 6.75)"
                                            )

                                            OutlinedTextField(
                                                value = doc.observacion,
                                                onValueChange = { vm.actualizarObservacion(doc.id, it) },
                                                label = { Text("Observación de la evaluación") },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 2,
                                                maxLines = 4
                                            )

                                            OutlinedButton(
                                                onClick = { vm.guardarObservacion(doc) },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Guardar observación")
                                            }

                                            Button(
                                                onClick = { vm.guardarNota(doc) },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Guardar nota")
                                            }

                                            if (doc.notaGuardada.isNotBlank()) {
                                                Text(
                                                    "Nota guardada: ${doc.notaGuardada}",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            "perfil" -> {
                                SeccionPerfilProfesor(
                                    usuario = perfilDocente,
                                    documentosCargados = vm.documentos.size,
                                    onCambiarFoto = {
                                        selectorFoto.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onEditarPerfil = { mostrarDialogoEditar = true },
                                    onCerrarSesion = { vm.cerrarSesion() }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (vm.pantalla) {
                        "login" -> {
                            Spacer(Modifier.height(30.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_escuela_carabineros),
                                    contentDescription = "Logo Escuela de Carabineros",
                                    modifier = Modifier.size(56.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    text = "Bienvenido a ESFOCAR",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Plataforma para profesores")

                            Campo(vm.correo, { vm.correo = it }, "Correo electrónico")
                            Campo(vm.clave, { vm.clave = it }, "Contraseña", oculto = true)

                            Button(
                                onClick = { vm.iniciarSesion() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Text("Iniciar sesión")
                            }
                            OutlinedButton(
                                onClick = { vm.mensaje = ""; vm.pantalla = "registro" },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Registrar profesor")
                            }
                            Text("Usuario de prueba:\ndemo@esfocar.cl\nContraseña: Esfocar123")
                        }

                        "registro" -> {
                            Text("Registrar profesor", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Campo(vm.nombre, { vm.nombre = it }, "Nombre completo")
                            Campo(vm.correo, { vm.correo = it }, "Correo electrónico")
                            Campo(vm.clave, { vm.clave = it }, "Contraseña (mínimo 8 caracteres)", oculto = true)
                            Campo(vm.confirmarClave, { vm.confirmarClave = it }, "Confirmar contraseña", oculto = true)

                            Button(
                                onClick = { vm.registrarProfesor() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Crear cuenta")
                            }
                            TextButton(onClick = { vm.mensaje = ""; vm.pantalla = "login" }) {
                                Text("Volver")
                            }
                        }

                        "rubricas" -> PantallaRubricas(vm)

                        "visualizar_cargas" -> {
                            Text("Visualizar cargas", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("Documentos cargados y alumnos evaluados:")

                            if (vm.documentos.isEmpty()) {
                                Text("No hay documentos cargados.")
                            } else {
                                val filasDocumentos = vm.documentos.chunked(2)

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    filasDocumentos.forEach { fila ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            fila.forEach { doc ->
                                                Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(10.dp),
                                                        verticalArrangement = Arrangement.SpaceBetween,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = doc.nombre,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.sp,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = TextAlign.Center
                                                            )
                                                            HorizontalDivider()
                                                            Text(
                                                                text = "Alumno:",
                                                                fontSize = 11.sp,
                                                                color = MaterialTheme.colorScheme.secondary
                                                            )
                                                            Text(
                                                                text = doc.alumno.ifBlank { "Sin asignar" },
                                                                fontSize = 13.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = TextAlign.Center
                                                            )
                                                            if (doc.notaGuardada.isNotBlank()) {
                                                                Text(
                                                                    text = "Nota: ${doc.notaGuardada}",
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color.White
                                                                )
                                                            }
                                                        }

                                                        Column(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Button(
                                                                onClick = {
                                                                    try {
                                                                        val docUri = Uri.parse(doc.uri)
                                                                        val mimeType = when {
                                                                            doc.nombre.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                                                                            doc.nombre.endsWith(".doc", ignoreCase = true) -> "application/msword"
                                                                            doc.nombre.endsWith(".docx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                                                            else -> context.contentResolver.getType(docUri) ?: "*/*"
                                                                        }
                                                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                                                            setDataAndType(docUri, mimeType)
                                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                        }
                                                                        context.startActivity(Intent.createChooser(intent, "Abrir documento con..."))
                                                                    } catch (_: Exception) {
                                                                        vm.mensaje = "No tienes una aplicación instalada para abrir este archivo."
                                                                    }
                                                                },
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(30.dp),
                                                                contentPadding = PaddingValues(0.dp)
                                                            ) {
                                                                Text("Abrir", fontSize = 12.sp)
                                                            }

                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                OutlinedButton(
                                                                    onClick = { vm.pantalla = "calificar" },
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(28.dp),
                                                                    contentPadding = PaddingValues(0.dp)
                                                                ) {
                                                                    Text("Nota", fontSize = 11.sp)
                                                                }
                                                                OutlinedButton(
                                                                    onClick = { vm.eliminarDocumento(doc.id) },
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(28.dp),
                                                                    contentPadding = PaddingValues(0.dp)
                                                                ) {
                                                                    Text("Borrar", fontSize = 11.sp)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            if (fila.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { vm.pantalla = "documentos" },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Volver a documentos")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// COMPONENTE DE PERFIL PROFESOR / INSTRUCTOR ESFOCAR
// =========================================================================
@Composable
fun SeccionPerfilProfesor(
    usuario: Usuario,
    documentosCargados: Int,
    onCambiarFoto: () -> Unit,
    onEditarPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val verdeInstitucional = MaterialTheme.colorScheme.primary
    val verdeSuave = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Cabecera: foto, nombre, rango y cargo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = verdeInstitucional)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FotoPerfil(
                    fotoUri = usuario.fotoUri,
                    onClick = onCambiarFoto
                )
                TextButton(onClick = onCambiarFoto) {
                    Text(
                        text = if (usuario.fotoUri == null) "Agregar foto" else "Cambiar foto",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = usuario.nombre,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = usuario.rango.uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = usuario.cargo,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = usuario.reparticion,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Tarjeta 1: Datos del Docente
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Datos del Docente",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = verdeInstitucional
                )
                HorizontalDivider()
                FilaInfoDocente(Icons.Default.Person, "Nombre", usuario.nombre)
                FilaInfoDocente(Icons.Default.MilitaryTech, "Rango", usuario.rango)
                FilaInfoDocente(Icons.Default.Work, "Cargo", usuario.cargo)
                FilaInfoDocente(Icons.Default.MenuBook, "Asignatura principal", usuario.asignaturaPrincipal)
                FilaInfoDocente(Icons.Default.Badge, "RUT Institucional", usuario.rut)
                FilaInfoDocente(Icons.Default.Shield, "Escalafón", usuario.escalafon)
                FilaInfoDocente(Icons.Default.WorkspacePremium, "Trayectoria", "${usuario.anosServicio} años de servicio / docencia")
                FilaInfoDocente(Icons.Default.Email, "Correo Institucional", usuario.email)
                FilaInfoDocente(Icons.Default.Description, "Evaluaciones en plataforma", "$documentosCargados documentos activos")
            }
        }

        // Tarjeta 2: Perfil Académico y Doctrinario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Perfil Académico y Doctrinario",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = verdeInstitucional
                )
                HorizontalDivider()
                FilaInfoDocente(Icons.Default.AccountBalance, "Departamento Académico", usuario.departamentoAcademico)
                FilaInfoDocente(Icons.Default.Star, "Especialidad Policial", usuario.especialidad)

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cátedras / Asignaturas Impartidas:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                usuario.asignaturasImpartidas.forEach { ramo ->
                    Surface(
                        color = verdeSuave,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = verdeInstitucional,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = ramo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Botones de acción (cerrar sesión siempre al final, bajo todos los apartados)
        OutlinedButton(
            onClick = onEditarPerfil,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Edit, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Editar Ficha Docente")
        }

        Button(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar sesión")
        }
    }
}

@Composable
private fun FotoPerfil(fotoUri: Uri?, onClick: () -> Unit) {
    val context = LocalContext.current

    // Carga la imagen elegida desde la galería sin bloquear la interfaz
    val imagen by produceState<ImageBitmap?>(initialValue = null, key1 = fotoUri) {
        value = if (fotoUri == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    val source = ImageDecoder.createSource(context.contentResolver, fotoUri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val lado = maxOf(info.size.width, info.size.height)
                        decoder.setTargetSampleSize(maxOf(1, lado / 512))
                    }.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .size(104.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(3.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = imagen
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto del docente",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Sin foto de perfil",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
private fun FilaInfoDocente(icono: ImageVector, etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = etiqueta,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = etiqueta, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = valor.ifBlank { "No registrado" }, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DialogoEditarPerfilDocente(
    usuario: Usuario,
    onDismiss: () -> Unit,
    onGuardar: (Usuario) -> Unit
) {
    var nombre by remember { mutableStateOf(usuario.nombre) }
    var rango by remember { mutableStateOf(usuario.rango) }
    var cargo by remember { mutableStateOf(usuario.cargo) }
    var reparticion by remember { mutableStateOf(usuario.reparticion) }
    var departamento by remember { mutableStateOf(usuario.departamentoAcademico) }
    var especialidad by remember { mutableStateOf(usuario.especialidad) }
    var asignaturas by remember { mutableStateOf(usuario.asignaturasImpartidas.joinToString(", ")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Ficha Docente", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del docente") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = rango,
                    onValueChange = { rango = it },
                    label = { Text("Rango") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Cargo") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = asignaturas,
                    onValueChange = { asignaturas = it },
                    label = { Text("Asignaturas (separadas por coma)") },
                    supportingText = { Text("La primera es la asignatura principal") }
                )
                OutlinedTextField(
                    value = reparticion,
                    onValueChange = { reparticion = it },
                    label = { Text("Grupo de Formación / Sede") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = departamento,
                    onValueChange = { departamento = it },
                    label = { Text("Departamento Académico") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = especialidad,
                    onValueChange = { especialidad = it },
                    label = { Text("Especialidad Policial") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onGuardar(
                    usuario.copy(
                        nombre = nombre.trim().ifBlank { usuario.nombre },
                        rango = rango.trim().ifBlank { usuario.rango },
                        cargo = cargo.trim().ifBlank { usuario.cargo },
                        reparticion = reparticion.trim(),
                        departamentoAcademico = departamento.trim(),
                        especialidad = especialidad.trim(),
                        asignaturasImpartidas = asignaturas
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    )
                )
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun Campo(valor: String, cambio: (String) -> Unit, etiqueta: String, oculto: Boolean = false) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None
    )
}

@Composable
fun Boton(texto: String, accion: () -> Unit) {
    Button(
        onClick = accion,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text(texto, fontSize = 17.sp)
    }
}

// =========================================================================
// API EXTERNA: tarjeta de próximos feriados (Nager.Date vía Retrofit)
// =========================================================================
@Composable
private fun TarjetaFeriados(
    feriados: List<com.example.esfocar.model.FeriadoDto>,
    error: String?,
    onReintentar: () -> Unit
) {
    val formato = remember { DateTimeFormatter.ofPattern("dd-MM-yyyy") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Próximos feriados (Chile)",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider()
            when {
                error != null -> {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
                feriados.isEmpty() -> Text("Cargando feriados…")
                else -> feriados.forEach { f ->
                    val fecha = runCatching { LocalDate.parse(f.date).format(formato) }.getOrDefault(f.date)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(f.localName, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Text(fecha, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// =========================================================================
// RÚBRICAS: CRUD completo contra /api/rubricas
// =========================================================================
@Composable
private fun PantallaRubricas(vm: EsfocarViewModel) {
    // null = diálogo cerrado; Rubrica(id = 0, ...) = nueva; otra = edición
    var enEdicion by remember { mutableStateOf<Rubrica?>(null) }
    var rubricaAEliminar by remember { mutableStateOf<Rubrica?>(null) }

    Text("Rúbricas de evaluación", fontSize = 25.sp, fontWeight = FontWeight.Bold)

    Button(
        onClick = { enEdicion = Rubrica(id = 0, nombre = "") },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Nueva rúbrica")
    }

    if (vm.rubricas.isEmpty()) {
        Text(
            "Aún no hay rúbricas creadas.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    vm.rubricas.forEach { rubrica ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(rubrica.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                HorizontalDivider()
                rubrica.criterios.forEach { c ->
                    Text(
                        "• ${c.nombre} — ${c.porcentaje.toInt()}% (${c.puntaje.toInt()} pts)",
                        fontSize = 13.sp
                    )
                    if (!c.indicador.isNullOrBlank()) {
                        Text(
                            "   ${c.indicador}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { enEdicion = rubrica },
                        modifier = Modifier.weight(1f)
                    ) { Text("Editar") }
                    OutlinedButton(
                        onClick = { rubricaAEliminar = rubrica },
                        modifier = Modifier.weight(1f)
                    ) { Text("Eliminar") }
                }
            }
        }
    }

    OutlinedButton(
        onClick = { vm.pantalla = "calificar" },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Volver a calificar")
    }

    enEdicion?.let { rubrica ->
        DialogoRubrica(
            rubrica = rubrica,
            onDismiss = { enEdicion = null },
            onGuardar = { nombre, criterios ->
                vm.guardarRubrica(rubrica.id, nombre, criterios) { enEdicion = null }
            }
        )
    }

    rubricaAEliminar?.let { rubrica ->
        AlertDialog(
            onDismissRequest = { rubricaAEliminar = null },
            title = { Text("Eliminar rúbrica", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que quieres eliminar \"${rubrica.nombre}\"?") },
            confirmButton = {
                Button(onClick = {
                    vm.eliminarRubrica(rubrica.id)
                    rubricaAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { rubricaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DialogoRubrica(
    rubrica: Rubrica,
    onDismiss: () -> Unit,
    onGuardar: (String, List<CriterioForm>) -> Unit
) {
    var nombre by remember { mutableStateOf(rubrica.nombre) }
    val criterios = remember {
        mutableStateListOf<CriterioForm>().apply {
            if (rubrica.criterios.isEmpty()) add(CriterioForm()) else addAll(rubrica.criterios.map { it.toForm() })
        }
    }
    val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (rubrica.id == 0L) "Nueva rúbrica" else "Editar rúbrica",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la rúbrica") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                criterios.forEachIndexed { i, c ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Criterio ${i + 1}", fontWeight = FontWeight.SemiBold)
                                IconButton(onClick = { if (criterios.size > 1) criterios.removeAt(i) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Quitar criterio")
                                }
                            }
                            OutlinedTextField(
                                value = c.nombre,
                                onValueChange = { criterios[i] = c.copy(nombre = it) },
                                label = { Text("Nombre") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = c.indicador,
                                onValueChange = { criterios[i] = c.copy(indicador = it) },
                                label = { Text("Indicador") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = c.puntaje,
                                    onValueChange = { criterios[i] = c.copy(puntaje = it) },
                                    label = { Text("Puntaje") },
                                    keyboardOptions = decimal,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = c.porcentaje,
                                    onValueChange = { criterios[i] = c.copy(porcentaje = it) },
                                    label = { Text("Porcentaje") },
                                    keyboardOptions = decimal,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                TextButton(onClick = { criterios.add(CriterioForm()) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar criterio")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onGuardar(nombre, criterios.toList()) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
