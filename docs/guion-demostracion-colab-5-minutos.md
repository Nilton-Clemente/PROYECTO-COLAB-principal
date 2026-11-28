# COLAB | Guion de demostración — 5 minutos

## 1. Reparto y preparación (no leer durante la exposición)

**Integrantes:** Clemente Huaraka Nilton Javier · Piero Coronado Alexander · Alexis Prieto Huiza.

**Demostradores:** Clemente y Alexis. Piero no tiene parlamento ni acciones asignadas durante estos cinco minutos. El reparto es una propuesta para la exposición, no una atribución de quién desarrolló cada módulo.

**Hilo de la demostración:** información del proyecto en web → generación de planificación → consulta y confirmación de tareas en Android → gestión administrativa → cierre. Se evita mostrar tres sistemas desconectados: la web y Android trabajan sobre el mismo proyecto; administración mantiene cuentas y catálogos de la plataforma.

| Tiempo acumulado | Responsable | Pantalla / objetivo |
|---|---|---|
| 00:00–00:40 | Clemente | Detalles del proyecto: problema, objetivo, requerimientos y equipo. |
| 00:40–01:30 | Clemente | Generar la planificación y explicar brevemente la espera. |
| 01:30–02:10 | Clemente | Mostrar el plan y dar paso a Android. |
| 02:10–03:35 | Alexis | Abrir el mismo proyecto, revisar tareas y confirmar su viabilidad. |
| 03:35–04:45 | Alexis | Mostrar usuarios y crear una habilidad de demostración. |
| 04:45–05:00 | Clemente | Cierre. |

**Listo antes de iniciar el cronómetro**

- Web abierta en **Detalles del proyecto → Información**, con la sesión del creador iniciada. No comenzar en login ni crear el proyecto durante la demostración.
- Proyecto exclusivo para la exposición, todavía **sin planificación**, con objetivo general, fecha de entrega futura, al menos un requerimiento funcional y una tecnología. Tener dos integrantes activos como mínimo, con habilidades registradas en sus perfiles; comprobar que el botón permite generar.
- Android abierto y proyectado, con una cuenta que pertenece al mismo proyecto. Preferiblemente la misma cuenta creadora de la web, para que no haya diferencias de permisos; verificar en el ensayo que tendrá tareas asignadas.
- Administración abierta en otra pestaña, con sesión iniciada en **Gestión de usuarios**. Preparar el acceso a **Habilidades** y comprobar que no existe el nombre **Comunicación de equipo - Demo**.
- Backend de usuario, backend de administración, PostgreSQL y ambos clientes web iniciados. Android debe alcanzar el mismo backend de usuario que la web. Probar la proyección y los cambios de ventana, sin mostrar terminales ni credenciales.
- Preparar un segundo proyecto con planificación ya guardada, accesible desde web y Android, como respaldo. Identificarlo claramente como **ejemplo previamente generado**. No editar ni borrar la planificación principal para ensayar: utilizar proyectos de prueba distintos.
- Ensayar la generación con el proveedor que se utilizará. Si es el simulador (`mock`), decirlo; no presentarlo como una llamada real a IA. No cambiar configuración ni reiniciar servicios durante la exposición.
- Cronómetro visible solo para los expositores. Clemente maneja la web; Alexis maneja Android y administración. El cambio de pantalla está incluido en cada intervalo.

**Cómo usar este documento:** leer únicamente los párrafos marcados **DECIR**. Las acciones, alertas y alternativas son indicaciones internas. El cronograma suma 300 segundos, pero el tiempo real depende del ensayo y de la respuesta de los servicios.

<!-- salto -->

## 2. Clemente — web y planificación | 00:00–02:10

### 00:00–00:20 | Abrir con el proyecto, no con diapositivas

**EN PANTALLA:** permanecer en Información del proyecto. Señalar nombre y objetivo; no desplazarse por todo el formulario.

**DECIR — Clemente:**

“Buenos días. Somos Clemente, Piero y Alexis, y presentamos Colab, una plataforma para organizar proyectos colaborativos. Comenzamos directamente en el detalle de un proyecto ya registrado, donde reunimos la información que servirá de base para su planificación.”

### 00:20–00:40 | Dar contexto sin leer todos los campos

**EN PANTALLA:** señalar objetivo y un requerimiento; abrir Equipo y señalar a los integrantes. Al terminar, pulsar Planificación.

**DECIR — Clemente:**

“Aquí definimos qué queremos resolver, los requerimientos, las tecnologías y la fecha de entrega. También tenemos al equipo con sus habilidades registradas. Estos datos dan contexto a la propuesta y permiten revisar cómo se distribuyen las responsabilidades.”

### 00:40–01:30 | Generar la planificación

**EN PANTALLA:** pulsar **Generar planificación con IA** una sola vez al comenzar este intervalo. Mantener la página abierta mientras responde; no recargar ni volver a pulsar. Si termina pronto, señalar el resultado sin adelantar el cambio a Android; aprovechar el margen para mostrar una tarea.

**DECIR — Clemente, si el proveedor es real:**

“Ahora generamos la planificación con inteligencia artificial. El sistema utiliza el contexto del proyecto y del equipo para proponer etapas, tareas y responsables. La propuesta debe revisarse antes de iniciar el trabajo; no reemplaza la decisión de los integrantes.”

**SUSTITUIR SOLO LA PRIMERA FRASE si se usa `mock`:**

“Ahora ejecutamos el flujo de planificación con el proveedor simulado de demostración, sin llamar a una IA externa.”

**SI AÚN ESTÁ CARGANDO, DECIR UNA SOLA VEZ:**

“Mientras se procesa, destacamos que solo el creador puede generar el plan y que el sistema comprueba los datos mínimos del proyecto y las habilidades del equipo.”

**LÍMITE:** a 01:30 debe mostrarse un resultado. Si sigue cargando o falla, aplicar la alternativa de la sección 5. No prometer que siempre termina en este intervalo.

### 01:30–01:55 | Enseñar el resultado concreto

**EN PANTALLA:** mostrar una etapa y una tarea con responsable, fechas y dependencias. Elegir lo que exista realmente; no memorizar cantidades ni nombres de tareas generadas.

**DECIR — Clemente:**

“Este es el plan generado. Aquí observamos las etapas y, dentro de cada una, las tareas con sus responsables, fechas y dependencias. Así podemos identificar quién realiza cada actividad y qué trabajo debe completarse antes de continuar con el siguiente.”

### 01:55–02:10 | Explicar el estado y entregar la palabra

**EN PANTALLA:** dejar visible el plan; cambiar a la ventana Android al terminar la frase.

**DECIR — Clemente:**

“La planificación nace como propuesta y requiere la confirmación de los responsables para activarse. Alexis mostrará ahora cómo se consulta y participa en este mismo proyecto desde Android.”

<!-- salto -->

## 3. Alexis — Android | 02:10–03:35

### 02:10–02:30 | Demostrar continuidad entre plataformas

**EN PANTALLA:** desde Mis proyectos, abrir de nuevo el mismo proyecto para cargar su estado actual. Comprobar su nombre o código, sin esperar una actualización automática de una pantalla antigua. Si se activó el respaldo, abrir también ese proyecto de respaldo en Android.

**DECIR — Alexis:**

“En Android abrimos el mismo proyecto que acabamos de mostrar en la web. No estamos creando una copia: ambas interfaces consultan la información guardada por el backend. El integrante puede continuar la revisión desde el teléfono.”

### 02:30–03:05 | Mostrar las tareas del usuario

**EN PANTALLA:** pulsar **Mis tareas y confirmaciones**. Señalar una tarea asignada a la cuenta actual, su fecha y sus dependencias. Si la cuenta no tiene tareas, no intentar confirmar: usar la variante de la sección 5.

**DECIR — Alexis:**

“En Mis tareas vemos las actividades asignadas a este usuario, sus fechas y dependencias. Antes de comenzar, cada responsable revisa si el alcance y las estimaciones son viables. Puede confirmar sus tareas o solicitar cambios; así la propuesta se valida con la participación del equipo.”

### 03:05–03:35 | Ejecutar una confirmación real

**EN PANTALLA:** pulsar **Confirmar todas** y confirmar en el diálogo. Esperar la respuesta y mostrar el estado resultante. No hacer cambios de cuenta ni intentar confirmar por otros integrantes.

**DECIR — Alexis:**

“Confirmamos las tareas de esta cuenta. La planificación se activa cuando todos los responsables con tareas han confirmado; esta acción no completa las tareas. Una vez activa, permite registrar avances. Ahora pasamos al módulo de administración, separado del espacio de trabajo del estudiante.”

**NOTA INTERNA:** decir “confirmación registrada” solo después de recibir confirmación del servidor. Si aún faltan responsables, dejar visible la espera sin considerarla un error. Si se activa, señalar brevemente ese estado. No intentar registrar avances en esta ruta principal: activar todo el equipo y escribir un avance añade pasos que comprometen los cinco minutos.

<!-- salto -->

## 4. Alexis — administración; Clemente — cierre | 03:35–05:00

### 03:35–04:00 | Mostrar gestión de usuarios

**EN PANTALLA:** cambiar a administración, ya autenticada. En **Gestión de usuarios**, señalar el listado, los filtros y las acciones de una cuenta de prueba. No bloquear a quienes están usando la web o Android ni cambiar contraseñas.

**DECIR — Alexis:**

“En administración se gestionan las cuentas y los catálogos de la plataforma. Aquí podemos buscar usuarios, revisar su estado y acceder a las opciones de bloqueo, desbloqueo y restablecimiento de contraseña. Para no interrumpir la demostración, no modificaremos las cuentas que estamos utilizando.”

### 04:00–04:45 | Crear una habilidad y mostrar que se guardó

**EN PANTALLA:** abrir **Habilidades → Nueva habilidad**. Introducir los siguientes datos, pulsar **Crear** y buscar el nombre para mostrarlo en el listado. No elegir icono: es opcional y añade navegación.

| Campo | Valor preparado para escribir |
|---|---|
| Nombre | Comunicación de equipo - Demo |
| Área | Habilidades blandas |
| Icono | Sin icono |

**DECIR — Alexis:**

“También mantenemos las habilidades disponibles para los perfiles. Añadiremos una habilidad de demostración, con su nombre y área. Al guardarla, aparece en el catálogo administrado por la plataforma. Esto permite mantener las opciones que los estudiantes utilizan al registrar sus habilidades, sin modificar el código.”

**AL TERMINAR DE GUARDAR, DECIR:**

“Aquí vemos el registro creado. Con esto cerramos la demostración de administración.”

**NOTA INTERNA:** pronunciar la última frase únicamente si el registro se guardó. Si ya existe el nombre, mostrarlo como registro existente y no afirmar que acaba de crearse. No regresar a Android para comprobar el catálogo: consumiría el tiempo del cierre. Después del ensayo, limpiar solo el registro de prueba si no está asignado a nadie.

### 04:45–05:00 | Cierre — Clemente

**EN PANTALLA:** mantener el catálogo o volver a la pestaña del plan solo si el cambio ya se ensayó y es inmediato. No iniciar una nueva operación.

**DECIR — Clemente:**

“Colab conecta la planificación en web, la participación desde Android y la gestión administrativa. Así organizamos el trabajo y damos claridad sobre las responsabilidades del equipo. Muchas gracias.”

**FIN:** detenerse a los cinco minutos. Las preguntas quedan fuera del tiempo de demostración, si el jurado lo permite.

<!-- salto -->

## 5. Contingencias y ensayo (no leer salvo que se necesiten)

### Si a 01:30 la planificación sigue generándose o falla

**Clemente dice:** “La generación está tardando más de lo previsto. Para respetar el tiempo, mostraremos un ejemplo previamente generado y guardado en el sistema.”

- Cambiar a la pestaña del proyecto de respaldo. No cerrar, recargar ni duplicar la solicitud original. No afirmar que el respaldo es el resultado de la petición que sigue pendiente.
- Continuar con las etapas y tareas del respaldo; en Android abrir ese mismo respaldo. Si la navegación consume segundos, omitir la frase de transición de 01:55 y pasar directamente al bloque móvil a 02:10.
- Preparar el respaldo preferiblemente en PROPUESTA, con tareas de la cuenta Android sin confirmar. Si ya está ACTIVA, aplicar la variante siguiente. Nunca mostrar un respaldo de otra cuenta sin acceso.

### Si el respaldo está activo o las tareas ya están confirmadas

**Alexis sustituye el texto de 03:05 por:** “En este ejemplo las tareas ya fueron confirmadas. Aquí vemos su estado actual y la información asignada a esta cuenta. La confirmación valida la viabilidad; no significa que las tareas estén completadas. Continuamos con administración.”

No pulsar un botón inexistente ni intentar deshacer una confirmación. Si no hay tareas asignadas, mostrar el plan consultable y decir: “Esta cuenta no tiene tareas asignadas en este ejemplo; por eso no corresponde confirmar actividades.” No atribuirle tareas de otra persona.

### Si falla la conexión con Android

Dedicar como máximo diez segundos a una sola recarga. Si no recupera, Alexis dice: “El dispositivo no está recuperando la conexión. Para no consumir la demostración, continuamos con administración.” Si se prepararon capturas o una grabación propia, pueden mostrarlas brevemente **indicando que son una evidencia previa, no una operación en vivo**. No afirmar sincronización o guardado que no se haya comprobado.

### Si falla la creación de la habilidad

No repetir el envío sin comprobar el listado: podría haberse guardado aunque se perdiera la respuesta. Si el resultado es incierto, decir: “No se pudo confirmar el guardado; mantenemos el catálogo visible y continuamos con el cierre.” Si el tiempo se está agotando, mostrar el formulario y cancelar, aclarando que no se guardó. No borrar habilidades existentes para dejar sitio al ejemplo.

### Control de tiempo y recortes

- **01:30:** mostrar plan principal o respaldo. El servicio externo no puede consumir la demostración completa.
- **02:10:** Android en pantalla. No editar la planificación ni explicar todos los filtros.
- **03:35:** administración en pantalla. Si Android se retrasa, omitir la confirmación y mencionar que está disponible; no acelerar acciones a ciegas.
- **04:45:** Clemente inicia el cierre. Si todavía está abierto el formulario administrativo, cancelar si no hay un envío en curso. Si está guardando, dejarlo terminar sin afirmar el resultado.
- **05:00:** terminar. No añadir login, registro, creación de proyecto, invitaciones nuevas, confirmaciones de todo el equipo, restablecimiento de contraseñas ni notificaciones push. Los avisos actuales son internos de la aplicación, no push del sistema.

### Ensayo mínimo antes de exponer

- Hacer una pasada completa con cronómetro y proyección real, incluyendo los cambios de ventana y la escritura de los dos campos administrativos.
- Verificar qué cuenta tendrá tareas en Android y ensayar el diálogo **Confirmar todas** con un proyecto distinto del principal. No dar por hecho que una IA asignará tareas a todas las cuentas.
- Comprobar un proyecto de respaldo en ambos clientes y practicar el salto de 01:30.
- Al ensayar de nuevo, usar otro proyecto sin planificación y retirar únicamente el registro administrativo de prueba si es seguro. No se puede regenerar una planificación ya existente con el botón de generación.
- Hablar con naturalidad y señalar lo visible. No leer indicaciones internas ni agregar datos de rendimiento, cantidades de tareas o promesas de actualización instantánea.

**Alcance de la preparación del guion:** nombres de pantallas, botones y reglas contrastados con el código de la rama `version-estable`. No se han iniciado servicios, generado planes, creado habilidades ni modificado cuentas para preparar este documento. La duración real de generación y el estado de las cuentas deben verificarse en el ensayo.
