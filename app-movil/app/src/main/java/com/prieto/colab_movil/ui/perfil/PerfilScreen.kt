package com.prieto.colab_movil.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prieto.colab_movil.data.model.HabilidadDto
import com.prieto.colab_movil.ui.components.ColabBottomBar
import com.prieto.colab_movil.ui.components.ColabTopBar
import com.prieto.colab_movil.ui.components.EstadoCarga
import com.prieto.colab_movil.ui.components.EstadoError
import com.prieto.colab_movil.ui.components.SeccionPrincipal
import com.prieto.colab_movil.ui.theme.ColabTheme

// ---------------------------------------------------------
// COLORES INSPIRADOS EN EL DISEÑO ORIGINAL DE STITCH
// ---------------------------------------------------------

private fun iniciales(nombre: String): String {
    val partes = nombre.trim().split(" ").filter { it.isNotBlank() }
    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes.first().take(1).uppercase()
        else -> (partes.first().take(1) + partes.last().take(1)).uppercase()
    }
}

// ---------------------------------------------------------
// PANTALLA PRINCIPAL "MI PERFIL"
// ---------------------------------------------------------

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel = viewModel(),
    onProyectosClick: () -> Unit = {},
    onInvitacionesClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onNotificacionesClick: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onCatalogo: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ColabTopBar(
                onNotificaciones = onNotificacionesClick,
                onPerfil = onPerfilClick
            )
        },
        bottomBar = {
            ColabBottomBar(
                seleccionada = SeccionPrincipal.PERFIL, onProyectos = onProyectosClick,
                onInvitaciones = onInvitacionesClick, onPerfil = onPerfilClick
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is PerfilUiState.Loading -> EstadoCarga(modifier = Modifier.padding(paddingValues))

            is PerfilUiState.Error -> EstadoError(
                onReintentar = { viewModel.cargar() }, modifier = Modifier.padding(paddingValues)
            )

            is PerfilUiState.Success -> {
                ContenidoPerfil(
                    state = state,
                    onEliminar = { viewModel.eliminarHabilidad(it) },
                    onCerrarSesion = onCerrarSesion,
                    onCatalogo = onCatalogo,
                    paddingValues = paddingValues
                )
            }
        }
    }
}

@Composable
private fun ContenidoPerfil(
    state: PerfilUiState.Success,
    onEliminar: (Long) -> Unit,
    onCerrarSesion: () -> Unit,
    onCatalogo: () -> Unit,
    paddingValues: PaddingValues
) {
    ContenidoPerfilRedisenado(state, onEliminar, onCerrarSesion, paddingValues, onCatalogo)
}

// ---------------------------------------------------------
// PERFIL DEL ESTUDIANTE (datos reales del usuario)
// ---------------------------------------------------------

@Composable
fun PerfilEstudiante(
    nombre: String,
    email: String,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iniciales(nombre),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Spacer(Modifier.height(8.dp))

                Text(
                    text = nombre,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = "✉  $email",
                    fontSize = 11.sp,
                    color = ColabTheme.colors.subtleText
                )

                Spacer(Modifier.height(5.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Text(text = "relleno intencional ._.")
                    TextButton(
                        onClick = onCerrarSesion,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Cerrar sesión", color = ColabTheme.colors.destructiveText)
                    }
                }

            }
        }
    }
}

// ---------------------------------------------------------
// ENCABEZADOS DE SECCIÓN
// ---------------------------------------------------------

@Composable
fun EncabezadoSeccion(
    titulo: String,
    subtitulo: String,
    contador: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = titulo,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = if (titulo == "Mis habilidades") MaterialTheme.colorScheme.surfaceContainerHigh else ColabTheme.colors.successContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = contador,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 5.dp
                    ),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (titulo == "Mis habilidades") MaterialTheme.colorScheme.primary else ColabTheme.colors.success
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = subtitulo,
            color = ColabTheme.colors.subtleText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

// ---------------------------------------------------------
// TARJETA DE HABILIDAD DEL USUARIO
// ---------------------------------------------------------

@Composable
fun TarjetaHabilidad(
    habilidad: HabilidadDto,
    onEliminar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = habilidad.area ?: "General",
                modifier = Modifier.padding(
                    horizontal = 7.dp,
                    vertical = 4.dp
                ),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = habilidad.nombre,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onEliminar,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            shape = RoundedCornerShape(9.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = ColabTheme.colors.destructiveText
            )
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar habilidad",
                modifier = Modifier.size(16.dp)
            )

            Spacer(Modifier.width(4.dp))

            Text(
                text = "Eliminar",
                fontSize = 11.sp
            )
        }
    }
}

// ---------------------------------------------------------
// BUSCADOR DEL CATÁLOGO
// ---------------------------------------------------------

@Composable
fun Buscador(
    texto: String,
    onTextoCambio: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Buscar",
            tint = ColabTheme.colors.subtleText
        )

        Spacer(Modifier.width(10.dp))

        BasicTextField(
            value = texto,
            onValueChange = onTextoCambio,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (texto.isEmpty()) {
                        Text(
                            text = "Buscar en catálogo...",
                            color = ColabTheme.colors.subtleText,
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            }
        )

        if (texto.isNotEmpty()) {
            IconButton(
                onClick = { onTextoCambio("") },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Limpiar búsqueda",
                    tint = ColabTheme.colors.subtleText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------
// FILTROS POR CATEGORÍA (dinámicos según el catálogo)
// ---------------------------------------------------------

@Composable
fun FiltrosCategorias(
    categorias: List<String>,
    seleccionada: String,
    onSeleccionar: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        categorias.forEach { categoria ->
            val activo = categoria == seleccionada

            Surface(
                onClick = { onSeleccionar(categoria) },
                shape = RoundedCornerShape(50),
                color = if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
            ) {
                Text(
                    text = categoria,
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 9.dp
                    ),
                    color = if (activo) MaterialTheme.colorScheme.onPrimary else ColabTheme.colors.subtleText,
                    fontSize = 10.sp,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

// ---------------------------------------------------------
// TARJETA DEL CATÁLOGO DE TECNOLOGÍAS
// ---------------------------------------------------------

@Composable
fun TarjetaCatalogo(
    habilidad: HabilidadDto,
    onAgregar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = habilidad.nombre.take(1).uppercase(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = habilidad.nombre,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = habilidad.area ?: "General",
                fontSize = 11.sp,
                color = ColabTheme.colors.subtleText
            )
        }

        Button(
            onClick = onAgregar,
            shape = RoundedCornerShape(9.dp),
            contentPadding = PaddingValues(
                horizontal = 10.dp,
                vertical = 5.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColabTheme.colors.success,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            modifier = Modifier.height(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar tecnología",
                modifier = Modifier.size(16.dp)
            )

            Spacer(Modifier.width(3.dp))

            Text(
                text = "Agregar",
                fontSize = 11.sp
            )
        }
    }
}

// ---------------------------------------------------------
// ESTADO VACÍO
// ---------------------------------------------------------

@Composable
fun MensajeVacio(mensaje: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = mensaje,
            modifier = Modifier.padding(20.dp),
            color = ColabTheme.colors.subtleText,
            fontSize = 13.sp
        )
    }
}

