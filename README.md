# Colab

Colab ayuda a estudiantes a organizar proyectos académicos de software, colaborar con su equipo y dar seguimiento a las tareas. Puede generar propuestas de planificación con La BestIA, la integración de inteligencia artificial de TECSUP. Para probar el flujo en local no necesitas acceso a ese servicio: puedes usar el modo `mock`.

## Documentación

| Si quieres… | Empieza aquí |
| --- | --- |
| Configurar y arrancar los backends en tu equipo | [Variables de entorno e inicio rápido](docs/variables-entorno-backends.md#inicio-rápido) |
| Publicar las webs y las API en Ubuntu con HTTPS | [Manual de despliegue](docs/manual-despliegue-colab.md) |
| Configurar Android para conectarse al servidor | [Conectar Android](docs/manual-despliegue-colab.md#6-conectar-android) |
| Consultar la API de administración y sus pruebas | [Backend de administración](backend-admin/README.md) |

## Estructura del repositorio

| Carpeta | Función |
| --- | --- |
| [`web-usuario/`](web-usuario/) | Web de usuarios en React y Vite. |
| [`app-movil/`](app-movil/) | Aplicación Android en Kotlin y Jetpack Compose. |
| [`backend-usuario/`](backend-usuario/) | API Spring Boot de usuarios y proyectos. Flyway gestiona el esquema `usuario`. |
| [`web-admin/`](web-admin/) | Panel de administración en React y Vite. |
| [`backend-admin/`](backend-admin/) | API Django para administrar cuentas y catálogos. Django gestiona el esquema `admin`. |

Ambos backends usan la misma base PostgreSQL, `colab`. Arranca Spring Boot antes de Django para que Flyway prepare las tablas que usa el panel.

## Inicio rápido en local

1. Prepara PostgreSQL, Java 21 y Python 3. Crea una base local llamada `colab`. Para las webs también necesitas Node.js y npm.
2. Sigue la [guía de variables de entorno](docs/variables-entorno-backends.md) para arrancar Spring Boot en el puerto `8081`, aplicar las migraciones de Django y crear una cuenta administradora antes de iniciar Django en el puerto `8000`.
3. Desde la raíz del repositorio, inicia cada web en una terminal distinta:

   **Web de usuarios** — `http://localhost:5173`

   ```bash
   cd web-usuario
   npm ci
   npm run dev
   ```

   **Panel de administración** — `http://localhost:5174`

   ```bash
   cd web-admin
   npm ci
   npm run dev
   ```

Si un puerto está ocupado, usa la dirección que indique Vite. El panel envía sus peticiones a Django y carga los iconos desde Spring Boot; mantén ambos backends en ejecución.

## Despliegue en servidor

Usa el [manual de despliegue](docs/manual-despliegue-colab.md) para configurar PostgreSQL, los servicios con systemd y Nginx con HTTPS. Antes de publicar en Internet, actualiza Django a una serie con soporte y valida el despliegue completo en preproducción. No subas credenciales ni archivos locales de secretos al repositorio.


