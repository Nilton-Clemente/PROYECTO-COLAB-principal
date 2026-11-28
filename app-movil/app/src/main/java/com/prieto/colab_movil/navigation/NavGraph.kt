package com.prieto.colab_movil.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.prieto.colab_movil.data.session.SessionManager
import com.prieto.colab_movil.ui.invitaciones.InvitacionesScreen
import com.prieto.colab_movil.ui.login.LoginScreen
import com.prieto.colab_movil.ui.perfil.PerfilScreen
import com.prieto.colab_movil.ui.perfil.CatalogoScreen
import com.prieto.colab_movil.ui.planificacion.PlanificacionScreen
import com.prieto.colab_movil.ui.planificacion.EditarPlanificacionScreen
import com.prieto.colab_movil.ui.proyectos.formulario.CrearProyectoScreen
import com.prieto.colab_movil.ui.proyectos.detalle.DetalleProyectoScreen
import com.prieto.colab_movil.ui.proyectos.formulario.EditarProyectoScreen
import com.prieto.colab_movil.ui.proyectos.listado.ProyectosScreen
import com.prieto.colab_movil.ui.register.RegisterScreen
import com.prieto.colab_movil.ui.tareas.MisTareasScreen
import com.prieto.colab_movil.ui.tareas.RegistrarAvanceScreen
import com.prieto.colab_movil.ui.metricas.MetricasProyectoScreen
import com.prieto.colab_movil.ui.notificaciones.NotificacionesScreen
import com.prieto.colab_movil.ui.notificaciones.NotificacionesViewModel
import com.prieto.colab_movil.ui.notificaciones.NotificacionesUiState

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Proyectos : Screen("proyectos")
    object Notificaciones : Screen("notificaciones")
    object Perfil : Screen("perfil")
    object CatalogoHabilidades : Screen("catalogo_habilidades")
    object DetalleProyecto : Screen("proyecto_detalle/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "proyecto_detalle/$proyectoId"
    }
    object EditarProyecto : Screen("proyecto_editar/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "proyecto_editar/$proyectoId"
    }
    object CrearProyecto : Screen("crear_proyecto")
    object Invitaciones : Screen("invitaciones")
    object Planificacion : Screen("planificacion/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "planificacion/$proyectoId"
    }
    object EditarPlanificacion : Screen("planificacion_editar/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "planificacion_editar/$proyectoId"
    }
    object MisTareas : Screen("mis_tareas/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "mis_tareas/$proyectoId"
    }
    object Metricas : Screen("metricas/{proyectoId}") {
        fun createRoute(proyectoId: Long) = "metricas/$proyectoId"
    }
    object RegistrarAvance : Screen("registrar_avance/{proyectoId}/{tareaId}") {
        fun createRoute(proyectoId: Long, tareaId: Long) = "registrar_avance/$proyectoId/$tareaId"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { token ->
                    SessionManager.token = token
                    navController.navigate(Screen.Proyectos.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                },
                onForgotPasswordClick = {
                    Toast.makeText(context, "Recuperar contraseña", Toast.LENGTH_SHORT).show()
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { token ->
                    Toast.makeText(context, "¡Cuenta creada exitosamente!", Toast.LENGTH_LONG).show()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                },
                onRecoverPasswordClick = {
                    Toast.makeText(context, "Recuperar contraseña", Toast.LENGTH_SHORT).show()
                },
                onTermsClick = {
                    Toast.makeText(context, "Términos y condiciones TECSUP", Toast.LENGTH_SHORT).show()
                }
            )
        }

        composable(Screen.Proyectos.route) { entrada ->
            val eliminado by entrada.savedStateHandle.getStateFlow<Long?>("proyecto_eliminado", null).collectAsState()
            val notificacionesViewModel: NotificacionesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(entrada)
            val notificaciones by notificacionesViewModel.uiState.collectAsState()
            ProyectosScreen(
                notificacionesSinLeer = (notificaciones as? NotificacionesUiState.Success)?.noLeidas,
                onActualizarNotificaciones = notificacionesViewModel::cargar,
                proyectoEliminado = eliminado,
                onEliminacionConsumida = { entrada.savedStateHandle["proyecto_eliminado"] = null as Long? },
                onProyectoClick = { proyecto ->
                    navController.navigate(Screen.DetalleProyecto.createRoute(proyecto.id))
                },
                onPerfilClick = {
                    navController.navigate(Screen.Perfil.route)
                },
                onInvitacionesClick = {
                    navController.navigate(Screen.Invitaciones.route) { launchSingleTop = true }
                },
                onCrearClick = {
                    navController.navigate(Screen.CrearProyecto.route)
                },
                onNotificacionesClick = {
                    navController.navigate(Screen.Notificaciones.route) { launchSingleTop = true }
                }
            )
        }

        composable(Screen.Notificaciones.route) { entrada ->
            // Compartir la bandeja con el listado: al marcar leída se actualiza también la campana.
            val propietario = androidx.compose.runtime.remember(entrada) {
                runCatching { navController.getBackStackEntry(Screen.Proyectos.route) }.getOrDefault(entrada)
            }
            val notificacionesViewModel: NotificacionesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(propietario)
            NotificacionesScreen(onBack = { navController.popBackStack() }, viewModel = notificacionesViewModel)
        }

        composable(Screen.CrearProyecto.route) {
            CrearProyectoScreen(
                onGuardar = {
                    Toast.makeText(context, "Proyecto guardado correctamente", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onCancelar = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.DetalleProyecto.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val proyectoId = backStackEntry.arguments?.getLong("proyectoId") ?: 1L
            DetalleProyectoScreen(
                proyectoId = proyectoId,
                onBack = { navController.popBackStack() },
                onEditar = { navController.navigate(Screen.EditarProyecto.createRoute(proyectoId)) },
                onGenerarPlanificacion = { navController.navigate(Screen.Planificacion.createRoute(proyectoId)) },
                onMisTareas = { navController.navigate(Screen.MisTareas.createRoute(proyectoId)) },
                onMetricas = { navController.navigate(Screen.Metricas.createRoute(proyectoId)) },
                onEliminado = { id ->
                    Toast.makeText(context, "Proyecto eliminado definitivamente", Toast.LENGTH_SHORT).show()
                    val listado = runCatching { navController.getBackStackEntry(Screen.Proyectos.route) }.getOrNull()
                    if (listado != null) {
                        listado.savedStateHandle["proyecto_eliminado"] = id
                        navController.popBackStack(Screen.Proyectos.route, inclusive = false)
                    } else {
                        navController.navigate(Screen.Proyectos.route) {
                            popUpTo(Screen.DetalleProyecto.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.EditarProyecto.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val editProyectoId = backStackEntry.arguments?.getLong("proyectoId") ?: 1L
            EditarProyectoScreen(
                proyectoId = editProyectoId,
                onGuardado = { navController.popBackStack() },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Planificacion.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val planProyectoId = backStackEntry.arguments?.getLong("proyectoId") ?: 1L
            PlanificacionScreen(
                proyectoId = planProyectoId,
                onBack = { navController.popBackStack() },
                onEditar = { navController.navigate(Screen.EditarPlanificacion.createRoute(planProyectoId)) }
            )
        }

        composable(
            route = Screen.EditarPlanificacion.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val planProyectoId = backStackEntry.arguments?.getLong("proyectoId") ?: 1L
            EditarPlanificacionScreen(
                proyectoId = planProyectoId,
                onBack = { navController.popBackStack() },
                onGuardado = {
                    Toast.makeText(context, "Planificación actualizada correctamente", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.MisTareas.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val proyectoId = requireNotNull(backStackEntry.arguments).getLong("proyectoId")
            MisTareasScreen(
                proyectoId = proyectoId,
                onBack = { navController.popBackStack() },
                onRegistrarAvance = { tareaId ->
                    navController.navigate(Screen.RegistrarAvance.createRoute(proyectoId, tareaId))
                }
            )
        }

        composable(
            route = Screen.Metricas.route,
            arguments = listOf(navArgument("proyectoId") { type = NavType.LongType })
        ) { entrada ->
            MetricasProyectoScreen(
                proyectoId = requireNotNull(entrada.arguments).getLong("proyectoId"),
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.RegistrarAvance.route,
            arguments = listOf(
                navArgument("proyectoId") { type = NavType.LongType },
                navArgument("tareaId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val arguments = requireNotNull(backStackEntry.arguments)
            RegistrarAvanceScreen(
                proyectoId = arguments.getLong("proyectoId"),
                tareaId = arguments.getLong("tareaId"),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Perfil.route) { backStackEntry ->
            val perfilViewModel: com.prieto.colab_movil.ui.perfil.PerfilViewModel = androidx.lifecycle.viewmodel.compose.viewModel(backStackEntry)
            androidx.compose.runtime.LaunchedEffect(backStackEntry) {
                backStackEntry.savedStateHandle.getStateFlow("recargar_perfil", false).collect { recargar ->
                    if (recargar) {
                        perfilViewModel.cargar()
                        backStackEntry.savedStateHandle["recargar_perfil"] = false
                    }
                }
            }
            PerfilScreen(
                viewModel = perfilViewModel,
                onProyectosClick = {
                    navController.popBackStack(Screen.Proyectos.route, inclusive = false)
                },
                onInvitacionesClick = {
                    navController.navigate(Screen.Invitaciones.route) { launchSingleTop = true }
                },
                onPerfilClick = {},
                onCatalogo = { navController.navigate(Screen.CatalogoHabilidades.route) },
                onNotificacionesClick = {
                    navController.navigate(Screen.Notificaciones.route) { launchSingleTop = true }
                },
                onCerrarSesion = {
                    SessionManager.token = null
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.CatalogoHabilidades.route) {
            CatalogoScreen(onBack = {
                navController.previousBackStackEntry?.savedStateHandle?.set("recargar_perfil", true)
                navController.popBackStack()
            })
        }

        composable(Screen.Invitaciones.route) {
            InvitacionesScreen(
                onProyectosClick = {
                    navController.navigate(Screen.Proyectos.route) {
                        popUpTo(Screen.Proyectos.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onPerfilClick = {
                    navController.navigate(Screen.Perfil.route) { launchSingleTop = true }
                },
                onNotificacionesClick = {
                    navController.navigate(Screen.Notificaciones.route) { launchSingleTop = true }
                }
            )
        }
    }
}
