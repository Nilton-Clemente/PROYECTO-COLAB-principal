package com.prieto.colab_movil.ui.tareas

import androidx.compose.ui.graphics.Color

internal data class ColoresEstadoTarea(val fondo: Color, val texto: Color)

internal fun coloresEstadoTarea(estado: EstadoTarea, seleccionada: Boolean): ColoresEstadoTarea =
    if (seleccionada) {
        ColoresEstadoTarea(
            fondo = when (estado) {
                EstadoTarea.PENDIENTE -> Color(0xFF4B5563)
                EstadoTarea.EN_PROGRESO -> Color(0xFF1D4ED8)
                EstadoTarea.BLOQUEADA -> Color(0xFFB91C1C)
                EstadoTarea.COMPLETADA -> Color(0xFF15803D)
            },
            texto = Color.White
        )
    } else {
        ColoresEstadoTarea(Color(0xFFF3F4F6), Color(0xFF1F2937))
    }