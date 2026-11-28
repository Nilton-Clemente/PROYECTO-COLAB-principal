package com.prieto.colab_movil.ui.proyectos.listado

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prieto.colab_movil.data.model.EstadoProyecto
import com.prieto.colab_movil.data.model.IntegranteResponseDto
import com.prieto.colab_movil.data.model.ProyectoResponseDto
import com.prieto.colab_movil.data.model.TecnologiaDto
import com.prieto.colab_movil.data.model.estadoProyecto
import com.prieto.colab_movil.ui.components.ColabActualizar
import com.prieto.colab_movil.ui.components.ColabBottomBar
import com.prieto.colab_movil.ui.components.ColabTopBar
import com.prieto.colab_movil.ui.components.IconoHabilidad
import com.prieto.colab_movil.ui.components.SeccionPrincipal
import com.prieto.colab_movil.ui.theme.ColabTheme
import com.prieto.colab_movil.ui.proyectos.compartido.EstadoProyectoBadge
import com.prieto.colab_movil.ui.proyectos.compartido.iniciales

/* ───────────── Colores (tomados del DESIGN.md) ───────────── */

/* ───────────── Modelos ───────────── */
enum class Filtro(val estado: EstadoProyecto? = null) {
    TODOS, SIN_PLANIFICACION(EstadoProyecto.SIN_PLANIFICACION), PROPUESTA(EstadoProyecto.PLANIFICACION_PROPUESTA),
    EN_DESARROLLO(EstadoProyecto.EN_DESARROLLO), FINALIZADOS(EstadoProyecto.FINALIZADO), CANCELADOS(EstadoProyecto.CANCELADO);

    val label: String get() = estado?.titulo ?: "Todos"
    fun coincide(valor: EstadoProyecto) = estado == null || estado == valor
}

data class Proyecto(
    val id: Long = 0L,
    val codigo: String,
    val titulo: String,
    val estado: EstadoProyecto,
    val descripcion: String?,
    val tecnologias: List<TecnologiaDto>,
    val fechaEntrega: String?,
    val integrantes: List<IntegranteResponseDto> = emptyList(),
    val participacion: ParticipacionProyecto = ParticipacionProyecto.SIN_VERIFICAR
)

internal fun mapToProyecto(dto: ProyectoResponseDto, equipo: List<IntegranteResponseDto>, emailUsuario: String?): Proyecto {
    val codigo = "TEC-${dto.id}"
    val tecnologias = dto.tecnologias.orEmpty()

    return Proyecto(
        id = dto.id,
        codigo = codigo,
        titulo = dto.nombre,
        estado = dto.estadoProyecto,
        descripcion = dto.descripcion?.takeIf { it.isNotBlank() },
        tecnologias = tecnologias,
        fechaEntrega = dto.fechaEntrega,
        participacion = determinarParticipacion(emailUsuario, equipo),
        integrantes = equipo.filter { it.estado == "ACTIVO" }
            .sortedWith(compareBy({ it.rol != "CREADOR" }, { it.integranteId }))
    )
}

/* ───────────── Pantalla principal dinámicamente conectada ───────────── */
@Composable
fun ProyectosScreen(
    viewModel: ProyectosViewModel = viewModel(),
    onCrearClick: () -> Unit = {},
    onNotificacionesClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onProyectoClick: (Proyecto) -> Unit = {},
    onInvitacionesClick: () -> Unit = {},
    proyectoEliminado: Long? = null,
    onEliminacionConsumida: () -> Unit = {},
    notificacionesSinLeer: Int? = null,
    onActualizarNotificaciones: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(proyectoEliminado) {
        proyectoEliminado?.let {
            viewModel.retirarEliminado(it)
            onEliminacionConsumida()
        }
    }
    DisposableEffect(lifecycle, viewModel) {
        val observer = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                viewModel.cargarDatos()
                onActualizarNotificaciones()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    when (val state = uiState) {
        is ProyectosUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is ProyectosUiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = state.message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { viewModel.cargarDatos() }) {
                    Text("Reintentar")
                }
            }
        }
        is ProyectosUiState.Success -> {
            val pendientes = state.invitaciones.map { it.proyectoId }.toSet()
            val proyectos = state.proyectos.filterNot { it.id == proyectoEliminado || it.id in pendientes }
                .map { mapToProyecto(it, state.equipos[it.id].orEmpty(), state.emailUsuario) }
            val hayInvitaciones = state.invitaciones.isNotEmpty()
            ProyectosContent(
                nombre = state.nombre,
                proyectos = proyectos,
                onCrearClick = onCrearClick,
                onNotificacionesClick = onNotificacionesClick,
                onPerfilClick = onPerfilClick,
                onProyectoClick = onProyectoClick,
                onInvitacionesClick = onInvitacionesClick,
                hayInvitaciones = hayInvitaciones,
                actualizando = state.actualizando,
                aviso = state.aviso,
                onActualizar = { viewModel.cargarDatos(); onActualizarNotificaciones() },
                notificacionesSinLeer = notificacionesSinLeer
            )
        }
    }
}

@Composable
fun ProyectosContent(
    nombre: String = "Alonso",
    proyectos: List<Proyecto> = emptyList(),
    onCrearClick: () -> Unit = {},
    onNotificacionesClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onProyectoClick: (Proyecto) -> Unit = {},
    onInvitacionesClick: () -> Unit = {},
    hayInvitaciones: Boolean = false,
    actualizando: Boolean = false,
    aviso: String? = null,
    onActualizar: () -> Unit = {},
    notificacionesSinLeer: Int? = null
) {
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODOS) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val visibles = filtrarProyectos(proyectos, filtro, busqueda)
    val conteos = Filtro.entries.associateWith { f -> filtrarProyectos(proyectos, f, busqueda).size }
    val rolesSinVerificar = proyectos.any { it.participacion == ParticipacionProyecto.SIN_VERIFICAR }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ColabTopBar(onNotificacionesClick, onPerfilClick, colorIconoNotificaciones = MaterialTheme.colorScheme.onSurfaceVariant,
                notificacionesSinLeer = notificacionesSinLeer)
        },
        bottomBar = {
            ColabBottomBar(SeccionPrincipal.PROYECTOS, onProyectos = {},
                onInvitaciones = onInvitacionesClick, onPerfil = onPerfilClick,
                hayInvitaciones = hayInvitaciones, colorNoSeleccionado = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    ) { padding ->
        ColabActualizar(actualizando = actualizando, habilitado = !actualizando, onActualizar = onActualizar, modifier = Modifier.padding(padding)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("proyectos-lista"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (aviso != null) item { Text(aviso, color = ColabTheme.colors.destructiveText, fontSize = 13.sp) }
            item { Saludo(nombre, proyectos.size, onCrearClick) }
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    modifier = Modifier.fillMaxWidth().testTag("buscar-proyectos"),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("Buscar proyectos") },
                    placeholder = { Text("Nombre, código o tecnología", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = {
                        if (busqueda.isNotEmpty()) IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpiar búsqueda")
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
            item {
                FiltrosRow(filtro, conteos) { filtro = it }
            }
            if (rolesSinVerificar) item {
                Text(
                    if (actualizando) "Verificando tu participación en los proyectos…"
                    else "Hay proyectos cuyo rol no se pudo verificar. Desliza para reintentar.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
                )
            }
            if (visibles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val mensaje = when {
                            busqueda.isNotBlank() && filtro != Filtro.TODOS -> "No hay proyectos que coincidan con la búsqueda y este estado"
                            busqueda.isNotBlank() -> "No se encontraron proyectos con esta búsqueda"
                            filtro != Filtro.TODOS -> "No hay proyectos con este estado"
                            else -> "No hay proyectos disponibles"
                        }
                        Text(mensaje, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                    }
                }
            } else {
                items(visibles, key = { it.codigo }) { p ->
                    ProyectoCard(p, onClick = { onProyectoClick(p) })
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
        }
    }
}

/* ───────────── Cabecera y filtros ───────────── */
@Composable
private fun Saludo(nombre: String, total: Int, onCrear: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Hola, $nombre 👋",
                fontSize = 24.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = buildAnnotatedString {
                    append("Tienes ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                        append("$total proyectos")
                    }
                    append(" vinculados a este ciclo")
                },
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onCrear)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Outlined.Add, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
            Text("Crear", color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun FiltrosRow(seleccionado: Filtro, conteos: Map<Filtro, Int>, onSelect: (Filtro) -> Unit) {
    LazyRow(modifier = Modifier.testTag("filtros-estado"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(Filtro.entries) { f ->
            val activo = f == seleccionado
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .testTag("estado-${f.name}")
                    .background(if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onSelect(f) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    f.label, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (activo) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceDim)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        "${conteos[f] ?: 0}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/* ───────────── Tarjeta de proyecto ───────────── */
@Composable
private fun ProyectoCard(p: Proyecto, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("proyecto-${p.id}")
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                p.codigo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth().testTag("etiquetas-proyecto-${p.id}"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(Modifier.testTag("estado-proyecto-${p.id}")) { EstadoProyectoBadge(p.estado) }
                Text(
                    p.participacion.etiqueta,
                    modifier = Modifier
                        .testTag("rol-proyecto-${p.id}")
                        .clip(RoundedCornerShape(18.dp))
                        .background(when (p.participacion) {
                            ParticipacionProyecto.CREADOR -> MaterialTheme.colorScheme.primaryContainer
                            ParticipacionProyecto.PARTICIPANTE -> ColabTheme.colors.participantContainer
                            ParticipacionProyecto.SIN_VERIFICAR -> MaterialTheme.colorScheme.surfaceContainer
                        })
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    color = when (p.participacion) {
                        ParticipacionProyecto.CREADOR -> MaterialTheme.colorScheme.primary
                        ParticipacionProyecto.PARTICIPANTE -> ColabTheme.colors.participantText
                        ParticipacionProyecto.SIN_VERIFICAR -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                p.titulo, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            p.descripcion?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            p.tecnologias.forEach { IconoTecnologia(it) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FechaEntrega(p.fechaEntrega)
            if (p.integrantes.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    p.integrantes.forEach { integrante -> AvatarIntegranteProyecto(integrante) }
                }
            }
        }
    }
}

@Composable
private fun IconoTecnologia(tecnologia: TecnologiaDto) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clearAndSetSemantics { contentDescription = "Tecnología: ${tecnologia.nombre}" },
        contentAlignment = Alignment.Center
    ) {
        IconoHabilidad(tecnologia.nombre, tecnologia.icono, Modifier.size(24.dp), tamanoInicial = 14.sp)
    }
}

@Composable
private fun AvatarIntegranteProyecto(integrante: IntegranteResponseDto) {
    val creador = integrante.rol == "CREADOR"
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (creador) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
            .clearAndSetSemantics {
                contentDescription = "${if (creador) "Creador" else "Integrante"}: ${integrante.nombre}"
            },
        contentAlignment = Alignment.Center
    ) {
        Text(iniciales(integrante.nombre), fontSize = 11.sp, fontWeight = FontWeight.Bold,
            color = if (creador) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FechaEntrega(fecha: String?) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Outlined.Event, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Text("Entrega: ${fecha ?: "Por definir"}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

