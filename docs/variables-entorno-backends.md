# Variables de entorno de los backends de Colab

**Rama revisada:** `version-estable` · **Fecha:** 26 de noviembre de 2026.

## 1. Criterio de clasificación

- **Obligatoria:** no tiene valor por defecto y se necesita para la operación indicada.
- **Opcional:** el código proporciona un valor por defecto, incluso si es una cadena vacía. Esto no garantiza que ese valor permita conectarse a un servicio o usar todas las funciones.
- **Necesaria para una función:** una variable clasificada como opcional puede requerir un valor real para PostgreSQL, autenticación, integración entre backends o IA real. Se indica expresamente en las tablas.

Esta guía no contiene contraseñas locales, claves de API ni secretos reales. No modifica la configuración de ninguno de los servicios.

**Importante:** hay una diferencia entre el `application.yml` versionado y la configuración local actual de `backend-usuario`. El primero tiene una contraseña de base de datos literal; el segundo lee `${DB_PASSWORD:}`. Para que los ejemplos funcionen en ambos casos se utiliza `SPRING_DATASOURCE_PASSWORD`, sin copiar la contraseña versionada ni editar el YAML.

## 2. Backend de usuario — Spring Boot

Directorio de ejecución:

```text
/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario
```

### 2.1. Variables obligatorias

**No hay variables de entorno de aplicación sin valor de respaldo en la configuración revisada.** Spring tiene valores predeterminados o valores literales para sus propiedades. Esto no significa que pueda conectarse a PostgreSQL con cualquier configuración, ni que los secretos de desarrollo sean adecuados para un despliegue.

Para una ejecución real se recomienda configurar explícitamente la contraseña de PostgreSQL y un secreto JWT propio, como en el ejemplo de la sección 5.

### 2.2. Variables opcionales definidas por el proyecto

| Variable | Valor por defecto | Uso y condiciones |
|---|---|---|
| `DB_USERNAME` | `postgres` | Usuario de PostgreSQL. Solo sirve para Spring; Django utiliza `DB_USER`. |
| `JWT_SECRET` | Secreto de desarrollo definido en el YAML; omitido por seguridad | Firma los JWT de los estudiantes. Sustituirlo por un secreto aleatorio propio antes de desplegar. El código usa bytes UTF-8 y exige una clave de al menos 32 bytes. Mantenerla estable entre reinicios si se desea conservar la validez de los tokens existentes. |
| `JWT_EXPIRACION_MS` | `86400000` | Duración de los tokens en milisegundos: 24 horas. Usar un entero positivo. |
| `ADMIN_API_KEY` | Cadena vacía | Clave compartida con Django para restablecer contraseñas de estudiantes. **Necesaria para esa función**: debe ser no vacía e idéntica en ambos procesos. No es la contraseña de inicio de sesión del administrador. |
| `IA_PROVIDER` | `mock` | `mock` genera una planificación simulada sin llamar a la IA externa; `real` utiliza OpenWebUI. En el código actual, cualquier valor distinto de `real`, sin distinguir mayúsculas, selecciona el cliente simulado; usar solo los dos valores previstos. |
| `OPENWEBUI_URL` | `http://192.168.17.11:3000` | URL base de OpenWebUI. Solo se usa con `IA_PROVIDER=real`. El cliente añade `/api/chat/completions`; no incluir ese sufijo en la variable. El servicio debe ser accesible desde el backend. |
| `USER_API_KEY` | Cadena vacía | Token de OpenWebUI enviado como Bearer. **Necesario para usar la IA real si el servicio exige autenticación**. No se necesita en modo `mock`. |
| `MODEL` | `Qwen/Qwen3.6-35B-A3B-FP8` | Identificador del modelo solicitado a OpenWebUI. Solo se utiliza en modo `real`; debe estar disponible para la cuenta usada. |

### 2.3. Variables opcionales de Spring para sobrescribir la configuración

Estas variables estándar permiten cambiar propiedades existentes sin editar el YAML. Se muestran las relevantes para ejecutar este proyecto, no todas las opciones posibles de Spring Boot.

| Variable | Valor efectivo si no se define | Uso |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/colab` | Conexión JDBC completa. Cambiarla si la base, el host o el puerto son diferentes. |
| `SPRING_DATASOURCE_USERNAME` | `DB_USERNAME` o, si no se define, `postgres` | Sobrescribe directamente el usuario de conexión. Evitar definirla junto con `DB_USERNAME` con valores diferentes. |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña literal en el YAML versionado; `DB_PASSWORD` o cadena vacía en el YAML local | **Forma recomendada en esta guía** de establecer la contraseña en ambos escenarios. Debe coincidir con PostgreSQL si la conexión exige contraseña. Sobrescribe la propiedad del YAML. |
| `SERVER_PORT` | `8081` | Puerto HTTP del backend de usuario. Si cambia, ajustar también `BACKEND_USUARIO_URL` en Django y las URLs/proxies de los clientes. |

### 2.4. Particularidad de `DB_PASSWORD`

| Contexto | Comportamiento |
|---|---|
| YAML versionado de `version-estable` | La contraseña es literal y no referencia `DB_PASSWORD`. Exportar solo `DB_PASSWORD` **no cambia la contraseña de Spring**. |
| YAML local actual, no versionado | La contraseña se obtiene de `${DB_PASSWORD:}`: `DB_PASSWORD` es opcional, con cadena vacía por defecto. Si PostgreSQL exige contraseña, debe configurarse o usarse `SPRING_DATASOURCE_PASSWORD`. |
| Backend de administración | Django sí lee `DB_PASSWORD` directamente, con cadena vacía por defecto. |

No usar `DB_NAME`, `DB_HOST`, `DB_PORT` ni `DB_USER` para cambiar la conexión de Spring: el YAML revisado no los referencia. En Spring se puede usar `SPRING_DATASOURCE_URL` y las otras variables de la sección 2.3.

## 3. Backend de administración — Django

Directorio de ejecución:

```text
/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-admin
```

### 3.1. Variables obligatorias

| Variable | Valor por defecto | Cuándo es obligatoria |
|---|---|---|
| `ADMIN_PASSWORD` | No tiene | Para ejecutar `python manage.py crear_admin`. El comando la exige antes de comprobar si la cuenta existe. **No se necesita para iniciar el servidor ni para cada inicio de sesión** una vez creada la cuenta. El comando no cambia la contraseña de una cuenta existente. |

### 3.2. Variables opcionales con valor por defecto

| Variable | Valor por defecto | Uso y condiciones |
|---|---|---|
| `DJANGO_SECRET_KEY` | Cadena vacía | Clave secreta de Django. **Aunque tiene respaldo vacío y se clasifica aquí, debe establecerse para ejecutar el backend correctamente**: Django rechaza una `SECRET_KEY` vacía. Usar un secreto aleatorio propio y conservarlo entre reinicios; no reutilizar `JWT_SECRET`. |
| `DJANGO_DEBUG` | `false` | Activa depuración solo si su valor, convertido a minúsculas, es exactamente `true`. Para desarrollo puede usarse `true`; mantener `false` en un despliegue. |
| `DJANGO_ALLOWED_HOSTS` | `localhost,127.0.0.1` | Hosts permitidos, separados por comas, sin protocolo, puerto ni ruta. Añadir el nombre/IP usado para acceder al backend si corresponde. |
| `DB_NAME` | `colab` | Nombre de la base de datos PostgreSQL. Debe corresponder a la misma base usada por Spring. |
| `DB_USER` | `postgres` | Usuario PostgreSQL de Django. Puede ser distinto del de Spring si dispone de los permisos necesarios sobre las tablas correspondientes. |
| `DB_PASSWORD` | Cadena vacía | Contraseña del usuario PostgreSQL de Django. **Necesaria si PostgreSQL exige autenticación mediante contraseña**. |
| `DB_HOST` | `localhost` | Host PostgreSQL. |
| `DB_PORT` | `5432` | Puerto PostgreSQL. |
| `ADMIN_API_KEY` | Cadena vacía | Clave de llamadas internas a Spring para restablecer contraseñas de estudiantes. **Necesaria para esa función**, con el mismo valor no vacío que en `backend-usuario`. No interviene en el login del administrador. |
| `BACKEND_USUARIO_URL` | `http://localhost:8081` | URL base de Spring utilizada en las llamadas internas. No añadir `/api`; el código añade la ruta del endpoint. |
| `ADMIN_EMAIL` | `admin@tecsup.edu.pe` | Correo y nombre de usuario de la cuenta creada por `crear_admin`. Solo afecta a ese comando; no renombra cuentas ya existentes. |
| `DJANGO_SETTINGS_MODULE` | `backend_admin.settings` al usar `manage.py`, ASGI o WSGI | Selecciona el módulo de configuración. Normalmente no se exporta. Las pruebas aisladas usan `--settings=backend_admin.test_settings`. |

El puerto del servidor Django **no se lee de `SERVER_PORT` ni de una variable `PORT` en este proyecto**. En desarrollo se elige al ejecutar `python manage.py runserver 127.0.0.1:8000`; sin dirección, `runserver` utiliza su valor predeterminado.

## 4. Variables que deben coordinarse entre ambos servicios

| Dato | Backend de usuario | Backend de administración |
|---|---|---|
| Base PostgreSQL | Base, host y puerto dentro de `SPRING_DATASOURCE_URL` | `DB_NAME`, `DB_HOST`, `DB_PORT` |
| Usuario PostgreSQL | `DB_USERNAME` o `SPRING_DATASOURCE_USERNAME` | `DB_USER` |
| Contraseña PostgreSQL | Preferentemente `SPRING_DATASOURCE_PASSWORD` | `DB_PASSWORD` |
| Clave para restablecer contraseñas | `ADMIN_API_KEY` | `ADMIN_API_KEY`, exactamente igual |
| Dirección HTTP de Spring | Puerto `SERVER_PORT` o `8081` | `BACKEND_USUARIO_URL` apuntando a ese servicio |

Ambos backends comparten la base, no el esquema de sus tablas propias: Spring gestiona `usuario` con Flyway; Django gestiona `admin` con sus migraciones. Iniciar Spring para aplicar las migraciones antes de utilizar desde Django los catálogos y las cuentas de estudiantes. No generar migraciones Django para las tablas gestionadas por Flyway.

`JWT_SECRET`, `DJANGO_SECRET_KEY`, `ADMIN_API_KEY`, `ADMIN_PASSWORD` y `USER_API_KEY` tienen propósitos diferentes. Solo `ADMIN_API_KEY` debe coincidir entre los dos backends.

## 5. Comandos de ejecución local — macOS/Linux, zsh o bash

Los ejemplos asumen una base `colab` ya creada en PostgreSQL local, un usuario `postgres` con los permisos necesarios y las dependencias instaladas. Los secretos se introducen sin mostrarlos ni escribirlos como literales en el historial. `python3` debe estar disponible.

**Abrir dos terminales.** Un `export` afecta a la terminal donde se ejecuta y a sus procesos hijos; no se propaga a otra terminal ni a un backend que ya estaba arrancado. Reiniciar el proceso después de cambiar sus variables.

### 5.1. Terminal 1 — backend de usuario

```bash
cd '/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario'

# Opcionales: se explicitan los valores de la conexión local.
export DB_USERNAME='postgres'
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/colab'
export SPRING_DATASOURCE_PASSWORD="$(python3 -c 'import getpass; print(getpass.getpass("Contraseña PostgreSQL para Spring: "))')"

# Introducir un secreto propio de al menos 32 bytes UTF-8.
# Puede generarse una sola vez con: python3 -c 'import secrets; print(secrets.token_hex(32))'
# Conservarlo en un gestor de secretos y volver a introducir el mismo al reiniciar.
export JWT_SECRET="$(python3 -c 'import getpass; print(getpass.getpass("Secreto JWT de Spring: "))')"

# Introducir una clave propia; repetir exactamente esa misma clave en la terminal 2.
export ADMIN_API_KEY="$(python3 -c 'import getpass; print(getpass.getpass("Clave compartida entre backends: "))')"

# Opcional; ya es el valor por defecto y no necesita acceso a OpenWebUI.
export IA_PROVIDER='mock'

./mvnw spring-boot:run
```

Usar Java 21 o superior y tener el puerto `8081` disponible, salvo que se haya elegido otro con `SERVER_PORT`. No se necesita configurar las variables de la IA real para este ejemplo.

### 5.2. Terminal 2 — backend de administración

```bash
cd '/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-admin'
source venv/bin/activate

# Tiene valor por defecto vacío, pero hay que establecer una clave válida.
# Generarla una sola vez con: python3 -c 'import secrets; print(secrets.token_hex(32))'
export DJANGO_SECRET_KEY="$(python3 -c 'import getpass; print(getpass.getpass("Clave secreta de Django: "))')"

# Opcionales; se explicitan para mostrar la correspondencia con Spring.
export DB_NAME='colab'
export DB_USER='postgres'
export DB_HOST='localhost'
export DB_PORT='5432'
export DB_PASSWORD="$(python3 -c 'import getpass; print(getpass.getpass("Contraseña PostgreSQL para Django: "))')"

export ADMIN_API_KEY="$(python3 -c 'import getpass; print(getpass.getpass("Misma clave compartida de la terminal 1: "))')"
export BACKEND_USUARIO_URL='http://localhost:8081'
export DJANGO_ALLOWED_HOSTS='localhost,127.0.0.1'
export DJANGO_DEBUG='true'

python manage.py migrate

# Solo para crear la cuenta inicial; ADMIN_EMAIL puede omitirse si se acepta su defecto.
export ADMIN_EMAIL='admin@tecsup.edu.pe'
export ADMIN_PASSWORD="$(python3 -c 'import getpass; print(getpass.getpass("Contraseña de la cuenta administradora: "))')"
python manage.py crear_admin
unset ADMIN_PASSWORD

python manage.py runserver 127.0.0.1:8000
```

Si el entorno virtual usa otro nombre, cambiar únicamente la ruta de activación. Si la cuenta ya está creada y no se quiere ejecutar `crear_admin`, omitir `ADMIN_EMAIL`, `ADMIN_PASSWORD`, ese comando y el `unset` correspondiente. `runserver` es el servidor de desarrollo, no una receta de despliegue de producción.

### 5.3. Activar la IA real, cuando corresponda

Detener Spring y ejecutar en su terminal antes de iniciarlo otra vez:

```bash
export IA_PROVIDER='real'
export OPENWEBUI_URL='http://192.168.17.11:3000'
export MODEL='Qwen/Qwen3.6-35B-A3B-FP8'
export USER_API_KEY="$(python3 -c 'import getpass; print(getpass.getpass("Token de OpenWebUI: "))')"
./mvnw spring-boot:run
```

La dirección y el modelo mostrados son los valores actuales del proyecto, no una garantía de disponibilidad del servicio. Ajustarlos si cambian y comprobar el acceso a la red correspondiente. Para regresar al cliente simulado, establecer `IA_PROVIDER=mock` y reiniciar Spring.

## 6. Uso de archivos `.env` y protección de secretos

El código revisado no incorpora un cargador automático de `.env` para ninguno de estos backends. Crear un archivo con ese nombre no basta: las variables deben llegar al proceso mediante la terminal, la configuración de ejecución del IDE o el sistema de despliegue.

Si se utiliza un archivo **propio y de confianza**, con sintaxis compatible con la shell, puede cargarse antes de arrancar el backend:

```bash
# Desde el directorio del backend correspondiente, si allí existe ese archivo local.
set -a
source ./.env
set +a
```

`source` ejecuta el contenido del archivo: no cargar archivos desconocidos. Proteger los archivos de secretos con permisos restrictivos y no versionarlos. El `.gitignore` de la raíz ya excluye `.env` y `.env.local`. Tampoco guardar contraseñas reales en esta guía, en capturas ni en comandos que las impriman.

Antes de un despliegue, reemplazar el secreto JWT de desarrollo, establecer una clave Django propia, configurar las credenciales PostgreSQL correctas y usar una clave compartida no vacía si se habilita el restablecimiento de contraseñas. Conservar los secretos mediante un mecanismo seguro, no generarlos de nuevo en cada arranque.

## 7. Comprobaciones y errores frecuentes

| Síntoma | Qué revisar |
|---|---|
| Spring no conecta a PostgreSQL o indica que no se proporcionó contraseña | `SPRING_DATASOURCE_PASSWORD`, usuario, URL JDBC y proceso reiniciado. No depender solo de `DB_PASSWORD` con el YAML versionado. |
| Django no conecta a PostgreSQL | `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT` y permisos del usuario. |
| Django informa que `SECRET_KEY` no puede estar vacía | Exportar `DJANGO_SECRET_KEY` en la misma terminal/configuración que inicia Django. |
| `crear_admin` solicita `ADMIN_PASSWORD` | Definirla para ese comando o no ejecutarlo si no se necesita crear la cuenta. |
| Restablecer contraseña falla por clave de administración | `ADMIN_API_KEY` no vacía e idéntica en ambos procesos, `BACKEND_USUARIO_URL` correcta y ambos servicios reiniciados si cambió la configuración. |
| Django rechaza el host | Añadir a `DJANGO_ALLOWED_HOSTS` el host usado, sin protocolo ni puerto. |
| La IA externa falla | `IA_PROVIDER=real`, URL base, token, modelo disponible y conectividad. Si no se necesita IA externa, usar `mock`. |
| Cambiar `.env` o ejecutar un `export` no tiene efecto | Cargar las variables en el proceso correcto y reiniciar. No hay carga automática de `.env` en el código revisado. |

Comprobación de Django sin modificar datos, desde su directorio y con su entorno cargado:

```bash
python manage.py check
```

Este comando no sustituye una prueba de conexión, permisos o integración entre servicios. No ejecutar `migrate` ni `crear_admin` contra otra base sin confirmar primero el entorno de destino.

## 8. Fuentes verificadas en el repositorio

Todas las rutas de esta lista parten de `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab`:

- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario/src/main/resources/application.yml` — versión del repositorio y modificación local, sin divulgar credenciales.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario/src/main/java/com/colab/backend/security/JwtService.java` — uso de la clave y expiración JWT.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario/src/main/java/com/colab/backend/ia/IaConfig.java` — selección de proveedor y valores de respaldo.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario/src/main/java/com/colab/backend/ia/OpenWebUIPlanIAClient.java` — ruta y autenticación hacia OpenWebUI.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-usuario/src/main/java/com/colab/backend/controller/AdminController.java` — clave compartida no vacía.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-admin/backend_admin/settings.py` — variables y valores por defecto de Django.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-admin/core/management/commands/crear_admin.py` — requisitos de creación de la cuenta inicial.
- `/Users/niltonjavier/Desktop/PROYECTO COLAB (NEW)/Proyecto-Colab/backend-admin/core/services.py` — comunicación interna con Spring.

Validación adicional: se comprobaron los valores por defecto de Django y el rechazo de una `SECRET_KEY` vacía en un proceso aislado, sin conectar a la base de datos. Los ejemplos de comandos se validaron sintácticamente con bash y zsh, sin ejecutarlos. Esta guía documenta la configuración revisada; no modifica ni activa nuevas variables en el código.