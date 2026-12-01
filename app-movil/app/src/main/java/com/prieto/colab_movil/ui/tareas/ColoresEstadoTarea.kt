package com.prieto.colab_movil.ui.tareas

import androidx.compose.ui.graphics.Color
import com.prieto.colab_movil.ui.theme.ColabTaskColors

internal data class ColoresEstadoTarea(val fondo: Color, val texto: Color)

internal fun coloresEstadoTarea(
    estado: EstadoTarea,
    seleccionada: Boolean,
    colores: ColabTaskColors = ColabTaskColors()
): ColoresEstadoTarea =
    if (seleccionada) {
        ColoresEstadoTarea(
            fondo = when (estado) {
                EstadoTarea.PENDIENTE -> colores.pending
                EstadoTarea.EN_PROGRESO -> colores.inProgress
                EstadoTarea.BLOQUEADA -> colores.blocked
                EstadoTarea.COMPLETADA -> colores.completed
            },
            texto = colores.onSelected
        )
    } else {
        ColoresEstadoTarea(colores.unselected, colores.onUnselected)
    }