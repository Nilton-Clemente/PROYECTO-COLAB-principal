# Colores y tema de la aplicación móvil

## Organización

Dentro de `app-movil/app/src/main/java/com/prieto/colab_movil/ui/theme`:

- `Color.kt`: valores de la paleta (`ColabPalette`), internos al módulo.
- `Theme.kt`: esquemas Material claros y oscuros y entrada `ColabmovilTheme`.
- `ColabColors.kt`: roles adicionales, accesibles con `ColabTheme.colors` mediante un `CompositionLocal`.
- `Type.kt`: tipografía existente, sin cambios.

La aplicación continúa usando su arquitectura y sus dependencias actuales. No se añade una preferencia de apariencia: el modo sigue al sistema salvo que un preview o una prueba lo establezca explícitamente.

## Cómo consumir colores

Usar `MaterialTheme.colorScheme` para los roles estándar:

```kotlin
Text("Título", color = MaterialTheme.colorScheme.onSurface)
Surface(color = MaterialTheme.colorScheme.surface) {
    Text("Contenido")
}
```

Usar `ColabTheme.colors` para significados propios de Colab:

```kotlin
Surface(
    color = ColabTheme.colors.proposalContainer,
    contentColor = ColabTheme.colors.proposalText
) {
    Text("Planificación propuesta")
}
```

Cada fondo debe acompañarse de su rol de texto correspondiente. Por ejemplo, `brandAccent` se combina con `onBrandAccent`, no con `MaterialTheme.colorScheme.onPrimary`: sus fondos no tienen por qué ser iguales en modo oscuro.

No mantener paletas privadas ni construir un `lightColorScheme` dentro de una pantalla. Los helpers que consultan el tema son `@Composable`; los helpers puros reciben los colores como argumento. `coloresEstadoTarea` mantiene su naturaleza pura y recibe `ColabTheme.colors.tasks` desde Registrar avance.

## Política de colores dinámicos

`ColabmovilTheme` usa `dynamicColor = false` por defecto. Los controles Material reciben la identidad Colab en lugar de colores derivados del dispositivo. El parámetro sigue disponible para una integración explícita en Android 12 o superior; no hay un nuevo ajuste en la interfaz. Los roles extendidos conservan su significado y no se derivan del fondo de pantalla.

## Conservación de la apariencia

La migración conserva los valores explícitos previos en modo claro; no fusiona tonos por semejanza. Los controles que antes heredaban el tema inicial o dinámico pasan deliberadamente al tema Colab. Crear proyecto ya no impone un tema claro propio: usa el global y conserva las variantes de sus campos y contenedores con roles `form*`.

Excepciones intencionales:

| Uso | Política |
| --- | --- |
| Estado actual de tarea | Pendiente `#4B5563`, en progreso `#1D4ED8`, bloqueada `#B91C1C`, completada `#15803D`; texto blanco en ambos modos. |
| Opciones de estado no seleccionadas | Fondo `#F3F4F6`, texto `#1F2937` en ambos modos. Sin icono de selección añadido. |
| Tarjeta del usuario de Registrar avance | Fondo `#EAEDFF`, avatar `#3525CD`, iniciales blancas. También mantiene texto oscuro dentro de esa tarjeta al usar modo oscuro. |
| Otros acentos de Registrar avance | `progressAccent = #A5A3B9` y `progressNotice = #7171CC` conservados; no se normalizan a la marca. El aviso mantiene su texto histórico mediante `onProgressNotice`. |
| Autenticación | Conserva sus variantes históricas en claro mediante roles `auth*`, `login*`, `register*` y `password*`; tiene variantes oscuras. |
| Formularios, insignias y degradados | Conservan sus variantes claras por finalidad; reciben variantes oscuras específicas. |
| `Color.Transparent` | Permitido para indicar ausencia de relleno o borde; no es un nuevo color de marca. |

Los colores históricos de algunos acentos de Registrar avance no se presentan como una corrección de accesibilidad: mejorar su contraste exige una decisión visual independiente. Las pruebas de contraste cubren las parejas principales, insignias semánticas, estados y tarjeta del usuario, no todas las combinaciones históricas ni los elementos deshabilitados.

No se modifican transiciones, selección confirmada, peticiones, repositorios ni acciones disponibles de tareas.

## Añadir o modificar un color

1. Identificar su significado, no solo su hexadecimal.
2. Reutilizar un rol Material si encaja.
3. Si es específico de Colab, añadir un rol extendido y sus valores en la paleta; revisar claro y oscuro.
4. Definir fondo y contenido juntos cuando corresponda.
5. Añadir expectativas independientes en las pruebas para valores que deban permanecer fijos.
6. No cambiar dependencias ni reglas de negocio para introducir un color.

## Validación

- Compilación y pruebas locales: `:app:testDebugUnitTest`.
- Pruebas en emulador: `:app:connectedDebugAndroidTest`.
- `ColabThemeTest`: identidad predeterminada, cambio de modo en composición, valores aprobados, contraste y consumo de tema personalizado por la barra compartida.
- `ColoresEstadoTareaTest`: expectativas hexadecimales independientes y contraste de todas las opciones de estado.
- `RegistrarAvanceScreenTest`: conserva comprobación por píxeles de la tarjeta del usuario y añade su variante oscura.
- Auditoría: los literales hexadecimales de producción deben permanecer en `Color.kt`, no en las pantallas. Las expectativas de pruebas deben seguir siendo independientes de la implementación.

### Ejecución de esta migración (28 de noviembre de 2026)

- 101 pruebas unitarias: sin fallos ni omisiones.
- 136 pruebas de instrumentación en el emulador API 37: sin fallos ni omisiones.
- Auditoría de producción: ningún literal hexadecimal de color fuera de `Color.kt` y ningún esquema Material local fuera de `Theme.kt`.
- Se conserva pendiente una revisión visual manual exhaustiva de todas las pantallas y estados; las pruebas automatizadas no sustituyen esa revisión.