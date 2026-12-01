package com.prieto.colab_movil.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prieto.colab_movil.ui.components.ColabBarraSecundaria
import com.prieto.colab_movil.ui.tareas.EstadoTarea
import com.prieto.colab_movil.ui.tareas.coloresEstadoTarea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ColabThemeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun marcaColabEsPredeterminadaSinColoresDelDispositivo() {
        compose.setContent {
            ColabmovilTheme(darkTheme = false) {
                assertEquals(Color(0xFF3525CD), MaterialTheme.colorScheme.primary)
                assertEquals(Color(0xFFFAF8FF), MaterialTheme.colorScheme.background)
                assertEquals(Color.White, MaterialTheme.colorScheme.surface)
                assertEquals(Color(0xFF131B2E), MaterialTheme.colorScheme.onSurface)
                assertEquals(Color(0xFF3F2FD0), ColabTheme.colors.authPrimary)
                assertEquals(Color(0xFFE5E2FF), ColabTheme.colors.formPrimaryContainer)
                assertEquals(Color(0xFFA5A3B9), ColabTheme.colors.progressAccent)
                assertEquals(Color(0xFF7171CC), ColabTheme.colors.progressNotice)
            }
        }
    }

    @Test
    fun cambioDeModoActualizaRolesSinRecrearLaPantalla() {
        val oscuro = mutableStateOf(false)
        compose.setContent {
            ColabmovilTheme(darkTheme = oscuro.value) {
                Column {
                    Box(Modifier.size(20.dp).testTag("fondo").background(MaterialTheme.colorScheme.background))
                    Box(Modifier.size(20.dp).testTag("campo").background(ColabTheme.colors.formField))
                }
            }
        }
        assertPixel("fondo", Color(0xFFFAF8FF))
        assertPixel("campo", Color(0xFFF0F1FF))
        compose.runOnIdle { oscuro.value = true }
        assertPixel("fondo", Color(0xFF11121C))
        assertPixel("campo", Color(0xFF202232))
    }

    @Test
    fun estadosYTarjetaUsuarioConservanValoresAprobadosEnAmbosModos() {
        val oscuro = mutableStateOf(false)
        val fondos = mapOf(
            EstadoTarea.PENDIENTE to Color(0xFF4B5563),
            EstadoTarea.EN_PROGRESO to Color(0xFF1D4ED8),
            EstadoTarea.BLOQUEADA to Color(0xFFB91C1C),
            EstadoTarea.COMPLETADA to Color(0xFF15803D)
        )
        compose.setContent {
            ColabmovilTheme(darkTheme = oscuro.value) {
                val colores = ColabTheme.colors
                fondos.forEach { (estado, fondo) ->
                    val actual = coloresEstadoTarea(estado, true, colores.tasks)
                    val normal = coloresEstadoTarea(estado, false, colores.tasks)
                    assertEquals(fondo, actual.fondo)
                    assertEquals(Color.White, actual.texto)
                    assertEquals(Color(0xFFF3F4F6), normal.fondo)
                    assertEquals(Color(0xFF1F2937), normal.texto)
                    assertContrast(actual.fondo, actual.texto)
                    assertContrast(normal.fondo, normal.texto)
                }
                assertEquals(Color(0xFFEAEDFF), colores.userCard)
                assertEquals(Color(0xFF3525CD), colores.userAvatar)
                assertEquals(Color.White, colores.onUserAvatar)
                assertContrast(colores.userCard, colores.onUserCard)
                assertContrast(colores.userCard, colores.userCardMuted)
                assertContrast(colores.userAvatar, colores.onUserAvatar)
            }
        }
        compose.runOnIdle { oscuro.value = true }
        compose.waitForIdle()
    }

    @Test
    fun parejasPrincipalesYTintesSemanticosTienenContrasteEnAmbosModos() {
        listOf(LightColorScheme to LightColabColors, DarkColorScheme to DarkColabColors).forEach { (m, c) ->
            listOf(
                m.primary to m.onPrimary, m.primaryContainer to m.onPrimaryContainer,
                m.background to m.onBackground, m.surface to m.onSurface,
                m.surfaceContainer to m.onSurfaceVariant, m.secondary to m.onSecondary,
                m.error to m.onError, m.errorContainer to m.onErrorContainer,
                c.authPrimary to c.onAuthPrimary, c.authBackground to c.authText,
                c.authBackground to c.authMuted, c.brandAccent to c.onBrandAccent,
                c.proposalContainer to c.proposalText, c.developmentContainer to c.developmentText,
                c.finishedContainer to c.finishedText, c.cancelledContainer to c.cancelledText,
                c.participantContainer to c.participantText,
                c.notificationBadge to c.onNotificationBadge
            ).forEach { (fondo, texto) -> assertContrast(fondo, texto) }
            assertNotEquals(m.background, m.onBackground)
        }
    }

    @Test
    fun barraCompartidaRespetaUnTemaPersonalizadoEnLugarDeColoresFijos() {
        val personalizado = LightColorScheme.copy(background = Color(0xFF223344))
        compose.setContent {
            MaterialTheme(colorScheme = personalizado) {
                Box(Modifier.testTag("barra")) {
                    ColabBarraSecundaria("Tema de prueba", {})
                }
            }
        }
        val pixels = compose.onNodeWithTag("barra").captureToImage().toPixelMap()
        assertEquals(Color(0xFF223344), pixels[pixels.width - 4, 4])
    }

    private fun assertPixel(tag: String, esperado: Color) {
        val pixels = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
        assertEquals(esperado, pixels[pixels.width / 2, pixels.height / 2])
    }

    private fun assertContrast(fondo: Color, texto: Color) {
        val f = fondo.luminance().toDouble()
        val t = texto.luminance().toDouble()
        val ratio = (maxOf(f, t) + 0.05) / (minOf(f, t) + 0.05)
        assertTrue("$fondo / $texto: $ratio", ratio >= 4.5)
    }
}