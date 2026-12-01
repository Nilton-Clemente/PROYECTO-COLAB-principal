# Variables de entorno de Colab

Configura los dos backends para trabajar en local. Para un servidor con Nginx, HTTPS y systemd, usa el [manual de despliegue](manual-despliegue-colab.md).

- [Inicio rápido](#inicio-rápido)
- [Referencia de variables](#referencia-de-variables)
- [Activar la IA real](#activar-la-ia-real)
- [Archivos `.env` y secretos](#archivos-env-y-secretos)
- [Comprobaciones y errores comunes](#comprobaciones-y-errores-comunes)

## Inicio rápido

**Orden de arranque:** PostgreSQL → Spring Boot (`8081`) → Django (`8000`).

Antes de empezar:

- Ten PostgreSQL en ejecución, una base local `colab` creada, Java 21 y Python 3.
- Abre dos terminales en la raíz del proyecto. Las variables que exportas en una terminal no se copian a la otra.
- Usa una cuenta PostgreSQL de desarrollo con los permisos necesarios. Los ejemplos usan `postgres` solo para local; en servidor usa los roles del manual.
- Genera un valor distinto para `JWT_SECRET` y `DJANGO_SECRET_KEY`. Si vas a probar el restablecimiento de contraseñas, genera un tercer valor para `ADMIN_API_KEY` y usa **ese mismo valor en ambos backends**. Puedes ejecutar `python3 -c 'import secrets; print(secrets.token_hex(32))'` una vez por cada clave y guardarlas en un gestor de secretos. Los comandos de abajo las solicitan sin mostrar lo que escribes.

### 1. Terminal de usuarios — Spring Boot

```bash
cd backend-usuario

export SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:5432/colab'
export SPRING_DATASOURCE_USERNAME='postgres'
export SPRING_DATASOURCE_PASSWORD="$(python3 -c 'import getpass; print(getpass.getpass("Contraseña PostgreSQL para Spring: "))')"
export JWT_SECRET="$(python3 -c 'import getpass; print(getpass.getpass("Secreto JWT de Spring: "))')"
export ADMIN_API_KEY="$(python3 -c 'import getpass; print(getpass.getpass("Clave compartida (Enter si no se usa): "))')"
export IA_PROVIDER='mock'

./mvnw spring-boot:run
```

**Antes de continuar:** espera a que Spring indique que arrancó sin errores de Flyway. Flyway crea y actualiza las tablas del esquema `usuario` que también consulta Django.

### 2. Terminal de administración — Django

Desde la raíz del proyecto, entra con `cd backend-admin`. Si todavía no tienes un entorno virtual, créalo e instala las dependencias:

```bash
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements.txt
```

Activa el entorno (`venv/bin/activate` si el tuyo se llama `venv`) y configura la conexión. **Antes de ejecutar `migrate`, confirma que los valores `DB_*` apuntan a tu base local.** Django intenta crear el esquema `admin` cada vez que conecta, así que su rol PostgreSQL necesita `CREATE` sobre esa base aunque el esquema ya exista.

```bash
source .venv/bin/activate

export DJANGO_SECRET_KEY="$(python -c 'import getpass; print(getpass.getpass("Clave secreta de Django: "))')"
export DB_NAME='colab' DB_USER='postgres' DB_HOST='127.0.0.1' DB_PORT='5432'
export DB_PASSWORD="$(python -c 'import getpass; print(getpass.getpass("Contraseña PostgreSQL para Django: "))')"
export ADMIN_API_KEY="$(python -c 'import getpass; print(getpass.getpass("Misma clave compartida (Enter si no se usa): "))')"
export BACKEND_USUARIO_URL='http://127.0.0.1:8081'

python manage.py migrate
python manage.py check
```

Cuando `migrate` termine correctamente, crea la cuenta administradora si todavía no existe. Introduce un correo como nombre de usuario: es el identificador que espera el panel de Colab.

```bash
python manage.py createsuperuser
```

Inicia Django en local:

```bash
python manage.py runserver 127.0.0.1:8000
```

`runserver` es solo para desarrollo. Si cambias una variable, reinicia el backend que la lee.

## Referencia de variables

### Spring Boot (`backend-usuario`)

| Variable | Valor por defecto | Cuándo configurarla |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/colab` | Si cambia el host, puerto o nombre de la base. |
| `SPRING_DATASOURCE_USERNAME` | `DB_USERNAME` o `postgres` | Si usas otro rol de PostgreSQL. Si la defines, prevalece sobre `DB_USERNAME`. |
| `SPRING_DATASOURCE_PASSWORD` | Depende del YAML | Configúrala si PostgreSQL exige contraseña. Sobrescribe la propiedad del YAML. |
| `JWT_SECRET` | Hay un valor de desarrollo en el YAML | Usa tu propio secreto de al menos **32 bytes**; mantenlo estable entre reinicios para conservar los tokens. |
| `JWT_EXPIRACION_MS` | `86400000` (24 h) | Si necesitas cambiar la duración del token. Usa un entero positivo en milisegundos. |
| `ADMIN_API_KEY` | Vacía | Para restablecer contraseñas desde Django. Debe ser no vacía e idéntica en ambos. |
| `SERVER_PORT` | `8081` | Si el puerto está ocupado. Actualiza también `BACKEND_USUARIO_URL` y los clientes o proxies que apuntan a Spring. |
| `SERVER_ADDRESS` | No fijada en el YAML | Si necesitas limitar la escucha; el manual usa `127.0.0.1` detrás de Nginx. |

> **Contraseña de PostgreSQL:** usa `SPRING_DATASOURCE_PASSWORD` para Spring y `DB_PASSWORD` para Django. Spring solo lee `DB_PASSWORD` si su YAML lo referencia; no depende de `DB_NAME`, `DB_HOST`, `DB_PORT` ni `DB_USER`.

### Django (`backend-admin`)

| Variable | Valor por defecto | Cuándo configurarla |
| --- | --- | --- |
| `DJANGO_SECRET_KEY` | Vacía | **Siempre.** No reutilices `JWT_SECRET`. |
| `DB_NAME`, `DB_HOST`, `DB_PORT` | `colab`, `localhost`, `5432` | Deben apuntar a la misma base que la URL JDBC de Spring. |
| `DB_USER`, `DB_PASSWORD` | `postgres`, vacía | Usa las credenciales del rol de Django. Puede ser distinto del de Spring. |
| `DJANGO_ALLOWED_HOSTS` | `localhost,127.0.0.1` | Si accedes con otro nombre o IP. Separa los hosts con comas, sin protocolo, puerto ni ruta. |
| `DJANGO_DEBUG` | `false` | `true` solo para diagnóstico local; deja `false` en servidor. |
| `ADMIN_API_KEY` | Vacía | Solo para el restablecimiento vía Spring; no es la contraseña de la cuenta administradora. |
| `BACKEND_USUARIO_URL` | `http://localhost:8081` | Si cambia la dirección de Spring. Usa la URL base sin `/api`. |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | `admin@tecsup.edu.pe`, sin valor | Solo para el comando `crear_admin`. La contraseña es obligatoria para ese comando, no para iniciar Django. No modifica una cuenta existente. `createsuperuser` no usa estas variables. |
| `DJANGO_SETTINGS_MODULE` | `backend_admin.settings` | Solo si necesitas otro módulo. Las pruebas aisladas usan `--settings=backend_admin.test_settings`. |

El puerto de Django se indica en `runserver` (local) o en Gunicorn (servidor); `SERVER_PORT` solo configura Spring.

## Activar la IA real

Deja `IA_PROVIDER=mock` si solo necesitas probar la planificación sin OpenWebUI. Para usar La BestIA, configura estas variables **en Spring** y reinícialo:

| Variable | Qué poner |
| --- | --- |
| `IA_PROVIDER` | `real`. Usa `mock` para volver a la simulación. |
| `OPENWEBUI_URL` | URL base accesible desde Spring, sin `/api/chat/completions`; el cliente añade esa ruta. |
| `USER_API_KEY` | Token de OpenWebUI si el servicio requiere autenticación. |
| `MODEL` | Identificador de un modelo disponible para esa cuenta en OpenWebUI. |

## Archivos `.env` y secretos

- Los backends **no cargan `.env` automáticamente**. Usa `export`, las variables de ejecución de tu IDE o el mecanismo del servidor.
- En Bash o Zsh, si creas un `.env` local propio y compatible con la shell, puedes ejecutar `set -a; source ./.env; set +a` desde el backend correspondiente. `source` ejecuta el contenido; no lo uses con archivos desconocidos.
- Guarda las credenciales fuera del repositorio y restringe el acceso al archivo, por ejemplo con `chmod 600 .env`. No publiques secretos en documentación, capturas ni logs. Si un secreto ya se publicó, rótalo.

## Comprobaciones y errores comunes

Desde otra terminal, estos comandos muestran el estado HTTP de cada backend:

```bash
# Spring: 200 para un icono público.
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8081/iconos/devicon/java.svg
# Django: 401 sin token para confirmar que la API de usuarios está protegida.
curl -sS -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8000/api/admin/usuarios/
```

| Si ves… | Revisa… |
| --- | --- |
| Fallo de autenticación PostgreSQL | Contraseña, rol y dirección. Spring usa `SPRING_DATASOURCE_*`; Django, `DB_*`. |
| `permission denied for database colab` al migrar Django | Que el rol de `DB_USER` tenga `CREATE` sobre la base. Si falla un catálogo, revisa también permisos de tablas y secuencias del esquema `usuario`. |
| Tablas del esquema `usuario` inexistentes | Que Spring haya completado Flyway en la misma base que usa Django. |
| `SECRET_KEY` vacía o `DisallowedHost` | `DJANGO_SECRET_KEY` o `DJANGO_ALLOWED_HOSTS`, respectivamente. |
| Falla el restablecimiento de contraseñas | `ADMIN_API_KEY` idéntica y no vacía en los dos procesos, y `BACKEND_USUARIO_URL` accesible desde Django. |
| Editaste `.env` pero no cambia nada | Vuelve a cargar las variables y reinicia el proceso. |

Configuración en el código: [Spring Boot](../backend-usuario/src/main/resources/application.yml) · [Django](../backend-admin/backend_admin/settings.py) · [Creación del esquema `admin`](../backend-admin/core/apps.py).