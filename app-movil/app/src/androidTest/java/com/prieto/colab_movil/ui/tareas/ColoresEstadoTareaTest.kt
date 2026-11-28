package com.prieto.colab_movil.ui.tareas

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ColoresEstadoTareaTest {
    @Test
    fun estadoSeleccionadoUsaSuColorYTextoBlanco() {
        val fondos = mapOf(
            EstadoTarea.PENDIENTE to Color(0xFF4B5563),
            EstadoTarea.EN_PROGRESO to Color(0xFF1D4ED8),
            EstadoTarea.BLOQUEADA to Color(0xFFB91C1C),
            EstadoTarea.COMPLETADA to Color(0xFF15803D)
        )
        fondos.forEach { (estado, fondo) ->
            val colores = coloresEstadoTarea(estado, seleccionada = true)
            assertEquals(fondo, colores.fondo)
            assertEquals(Color.White, colores.texto)
        }
    }

    @Test
    fun opcionesNoSeleccionadasCompartenFondoNeutroYTextoOscuro() {
        EstadoTarea.entries.forEach { estado ->
            val seleccionada = coloresEstadoTarea(estado, seleccionada = true)
            val normal = coloresEstadoTarea(estado, seleccionada = false)
            assertEquals(Color(0xFFF3F4F6), normal.fondo)
            assertEquals(Color(0xFF1F2937), normal.texto)
            assertTrue(estado.name, seleccionada.fondo.luminance() < normal.fondo.luminance())
            assertNotEquals(Color.White, normal.texto)
        }
    }

    @Test
    fun tituloYSubtituloTienenContrasteLegibleEnTodosLosEstados() {
        EstadoTarea.entries.forEach { estado ->
            listOf(false, true).forEach { seleccionada ->
                val colores = coloresEstadoTarea(estado, seleccionada)
                val fondo = colores.fondo.luminance().toDouble()
                val texto = colores.texto.luminance().toDouble()
                val contraste = (maxOf(fondo, texto) + 0.05) / (minOf(fondo, texto) + 0.05)
                assertTrue("${estado.name}, seleccionada=$seleccionada: $contraste", contraste >= 4.5)
                assertEquals(1f, colores.fondo.alpha)
                assertEquals(1f, colores.texto.alpha)
            }
        }
    }
}