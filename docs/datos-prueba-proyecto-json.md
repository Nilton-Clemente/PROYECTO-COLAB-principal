# Datos de prueba JSON — proyecto para la demostración

## 1. Para qué sirve

Este ejemplo permite crear **Reserva de salas de estudio - Demo**, un proyecto ficticio de software con objetivo, alcance, restricciones, requerimientos y casos de uso. Sirve como contexto para demostrar la planificación en Colab; **no implementa un sistema de reservas ni crea reservas reales**.

El JSON utiliza campos compatibles con la importación de la web y Android. No contiene credenciales, datos personales, IDs de usuarios ni una planificación prefabricada.

**Antes de copiar:**

- Copiar solamente el objeto entre `{` y `}`, sin las líneas de delimitación del bloque Markdown.
- `fechaEntrega` es el **31 de marzo de 2027**. Cambiarla por una fecha futura si se utiliza el ejemplo después de ese día.
- `tecnologiasIds` está vacío intencionalmente: permite importar sin depender de IDs que podrían ser distintos en cada base. **Antes de generar la planificación, seleccionar al menos una tecnología del catálogo real**.
- Los objetivos y flujos se representan como texto con `\n`, no como listas, para mantener compatibilidad con ambos clientes.

## 2. JSON completo listo para copiar

```json
{
  "nombre": "Reserva de salas de estudio - Demo",
  "descripcion": "Aplicación web para consultar salas de estudio, reservar horarios disponibles y cancelar reservas desde una cuenta institucional.",
  "problematica": "Los estudiantes coordinan el uso de las salas mediante mensajes y registros manuales. Esto provoca reservas duplicadas, poca visibilidad de los horarios y dificultades para cancelar una reserva a tiempo.",
  "objetivoGeneral": "Desarrollar una aplicación web que centralice la disponibilidad y la reserva de salas de estudio para evitar conflictos de horario y facilitar la organización de los estudiantes.",
  "objetivosEspecificos": "1. Consultar las salas y sus horarios disponibles por fecha.\n2. Registrar reservas sin superposición para una misma sala.\n3. Permitir que cada estudiante consulte y cancele sus reservas.\n4. Validar el funcionamiento mediante pruebas de los flujos principales.",
  "alcance": "Inicio de sesión con cuenta institucional.\nConsulta de salas por fecha y capacidad.\nRegistro de reservas de una hora.\nListado y cancelación de las reservas del usuario.\nPruebas de disponibilidad y conflictos de horario.",
  "restricciones": "Desarrollar un prototipo académico con React, Spring Boot y PostgreSQL.\nRequerir conexión al servidor para consultar y guardar datos.\nUsar datos ficticios durante las pruebas.\nExcluir pagos, integración con cerraduras, notificaciones push y conexión con sistemas externos.",
  "fechaEntrega": "2027-03-31",
  "tecnologiasIds": [],
  "requerimientosFuncionales": [
    {
      "descripcion": "Permitir al estudiante iniciar sesión con su cuenta institucional para acceder a las reservas."
    },
    {
      "descripcion": "Mostrar las salas disponibles para una fecha, indicando nombre, capacidad y horarios libres."
    },
    {
      "descripcion": "Permitir reservar una sala durante un bloque de una hora, indicando fecha y hora de inicio."
    },
    {
      "descripcion": "Impedir que dos reservas activas ocupen la misma sala en horarios superpuestos, incluso ante solicitudes simultáneas."
    },
    {
      "descripcion": "Mostrar a cada estudiante sus reservas con sala, fecha, horario y estado."
    },
    {
      "descripcion": "Permitir cancelar una reserva propia antes de su inicio y liberar el horario para otros estudiantes."
    }
  ],
  "requerimientosNoFuncionales": [
    {
      "descripcion": "Verificar en el servidor que cada estudiante solo pueda consultar el detalle y cancelar las reservas de su propia cuenta.",
      "categoria": "Seguridad"
    },
    {
      "descripcion": "Adaptar la interfaz a pantallas de escritorio y teléfono, con mensajes claros ante datos inválidos o conflictos de horario.",
      "categoria": "Usabilidad"
    },
    {
      "descripcion": "Conservar las reservas confirmadas después de reiniciar el servidor mediante almacenamiento persistente en PostgreSQL.",
      "categoria": "Disponibilidad"
    },
    {
      "descripcion": "Incluir pruebas automatizadas para el registro, los conflictos de horario y la cancelación de reservas.",
      "categoria": "Mantenibilidad"
    }
  ],
  "casosDeUso": [
    {
      "nombre": "Consultar disponibilidad de salas",
      "descripcion": "El estudiante revisa las salas y los bloques libres para una fecha seleccionada.",
      "actores": "Estudiante autenticado",
      "precondiciones": "El estudiante tiene una sesión activa y existen salas de prueba registradas.",
      "disparador": "El estudiante abre la consulta de salas.",
      "flujoPrincipal": "1. Seleccionar una fecha.\n2. Indicar la capacidad mínima requerida.\n3. Consultar las salas que cumplen el filtro.\n4. Visualizar los horarios disponibles de una sala.",
      "flujosAlternativos": "Si no hay disponibilidad, el estudiante cambia la fecha o la capacidad solicitada.",
      "excepciones": "Si falla la conexión, mostrar un error sin presentar la consulta fallida como ausencia de salas.",
      "postcondiciones": "El estudiante conoce la disponibilidad consultada; todavía no se crea ninguna reserva.",
      "reglasDeNegocio": "No ofrecer horarios pasados. La disponibilidad debe volver a comprobarse al registrar la reserva."
    },
    {
      "nombre": "Reservar una sala",
      "descripcion": "El estudiante confirma una reserva de una hora en un horario disponible.",
      "actores": "Estudiante autenticado",
      "precondiciones": "El estudiante tiene una sesión activa y ha seleccionado una sala con un horario disponible.",
      "disparador": "El estudiante selecciona un bloque y pulsa Reservar.",
      "flujoPrincipal": "1. Mostrar sala, fecha y horario seleccionados.\n2. Solicitar confirmación al estudiante.\n3. Validar en el servidor que el horario sigue libre.\n4. Guardar la reserva asociada a la cuenta autenticada.\n5. Mostrar la confirmación y actualizar la disponibilidad.",
      "flujosAlternativos": "El estudiante cancela la confirmación y vuelve a consultar horarios sin crear una reserva.",
      "excepciones": "Si otra cuenta ocupa el horario antes de confirmar, rechazar la reserva e informar del conflicto. Si no se puede confirmar el resultado del envío, consultar las reservas antes de repetirlo.",
      "postcondiciones": "La reserva confirmada aparece en el listado del estudiante y el bloque deja de estar disponible.",
      "reglasDeNegocio": "Cada reserva dura una hora. No se permiten reservas en el pasado ni reservas activas superpuestas para la misma sala."
    },
    {
      "nombre": "Cancelar una reserva propia",
      "descripcion": "El estudiante cancela una reserva futura para liberar el horario.",
      "actores": "Estudiante propietario de la reserva",
      "precondiciones": "Existe una reserva activa de la cuenta autenticada y todavía no ha comenzado.",
      "disparador": "El estudiante abre Mis reservas y selecciona Cancelar.",
      "flujoPrincipal": "1. Mostrar el detalle de la reserva.\n2. Solicitar confirmación de la cancelación.\n3. Verificar en el servidor la propiedad y la hora de inicio.\n4. Cambiar el estado a cancelada.\n5. Actualizar el listado y liberar el horario.",
      "flujosAlternativos": "El estudiante cierra el diálogo y conserva su reserva activa.",
      "excepciones": "Rechazar la cancelación si la reserva pertenece a otra cuenta o si el horario ya comenzó.",
      "postcondiciones": "La reserva queda cancelada y su horario vuelve a estar disponible para otras cuentas.",
      "reglasDeNegocio": "Solo el propietario puede cancelar su reserva. La cancelación conserva el registro histórico."
    }
  ]
}
```

## 3. Cómo utilizarlo en la web

1. Iniciar sesión en Colab con la cuenta que será creadora del proyecto.
2. En **Mis proyectos**, pulsar **Importar JSON**.
3. Pegar el objeto del apartado 2.
4. Si se conocen los IDs del entorno, desplegar **IDs de tecnologías disponibles** y sustituir `[]` en `tecnologiasIds` por los números que correspondan a React, Spring Boot y PostgreSQL. No deducir los IDs por el orden de una lista ni copiar IDs de otra base.
5. Pulsar **Crear proyecto**. La importación de la web valida y guarda el proyecto; no genera la planificación.
6. Si se dejó `tecnologiasIds` vacío, abrir **Más acciones → Editar proyecto**, seleccionar las tecnologías del catálogo y guardar.

Los nombres de tecnologías mencionados en las restricciones son solo texto: **no seleccionan automáticamente tecnologías**. La asociación efectiva se guarda mediante `tecnologiasIds` o la selección del formulario.

## 4. Cómo utilizarlo en Android

1. Abrir **Crear Proyecto → Importar JSON** y pegar el mismo objeto. También se puede guardar solamente ese objeto en un archivo `.json` UTF-8 y seleccionarlo desde el importador.
2. Pulsar **Validar JSON**, revisar el resumen y confirmar **Reemplazar formulario**. Esto sustituye el contenido del formulario, pero aún no crea el proyecto.
3. Seleccionar React, Spring Boot y PostgreSQL desde el catálogo si se mantuvo `tecnologiasIds` vacío.
4. Revisar la fecha y los campos; pulsar **Guardar Proyecto** y confirmar.

**Importante:** crear el proyecto una sola vez, en web **o** Android. Después, abrirlo en el otro cliente con una cuenta autorizada y conectada al mismo backend. Importar en ambos clientes crearía dos proyectos, no sincronizaría uno existente.

## 5. Preparación adicional para la exposición

- El JSON crea la información inicial del proyecto; **no incorpora automáticamente a Clemente, Piero ni Alexis**. El creador es la cuenta autenticada y las invitaciones se realizan desde Equipo.
- Para la demostración, preparar al menos dos integrantes activos con habilidades en sus perfiles y aceptar las invitaciones antes de exponer. Revisar los requisitos visibles de planificación y comprobarlos en un ensayo con otro proyecto.
- Confirmar que se guardó al menos una tecnología, el objetivo general, la fecha de entrega y los requerimientos funcionales.
- Dejar el proyecto principal **sin planificación** y abierto en su pantalla de detalles antes de empezar los cinco minutos.
- Generar la planificación únicamente cuando corresponda en el guion. El resultado dependerá del proveedor configurado: `real` llama al servicio de IA; `mock` devuelve una propuesta simulada.
- Los requisitos y casos de uso del JSON describen el sistema ficticio de reservas que se desea desarrollar. Las tareas, etapas, responsables y dependencias las propone el flujo de planificación de Colab; no deben añadirse a este JSON de creación.
- Para ensayos adicionales, cambiar el nombre por **Reserva de salas de estudio - Ensayo 02** y crear otro proyecto de prueba. No asumir que se puede regenerar la planificación de uno que ya tiene un plan.

## 6. Compatibilidad y comprobación

- No añadir campos como `id`, `creador`, `integrantes`, `estado`, `etapas` o `tareas`: no forman parte del JSON de creación revisado.
- No añadir `codigo` a los requerimientos del ejemplo común: el importador web no lo acepta, aunque Android sí admite esa variante.
- No sustituir `tecnologiasIds` por `tecnologias` si se utilizará el mismo objeto en web: la importación por nombres es una extensión de Android, no del importador web.
- Las descripciones de los requerimientos y los nombres de los casos de uso deben ser textos no vacíos. El ejemplo respeta además los límites del importador Android: nombre de hasta 60 caracteres, descripción de hasta 180 y problemática de hasta 300.
- La estructura se contrastó con `ProyectoRequest`, `leerProyectoJson` y `ProyectoJsonImporter`. La validación local no crea registros ni confirma qué tecnologías existen actualmente en una base en ejecución.
