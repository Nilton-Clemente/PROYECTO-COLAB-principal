# Despliegue de Colab en Ubuntu

Publica las dos webs de Colab y sus API en Ubuntu 24.04 LTS. Si solo quieres arrancar los backends en tu equipo, usa la [guía de variables de entorno](variables-entorno-backends.md).

**Orden de instalación:** PostgreSQL → Spring Boot → Django → webs y Nginx → validación.

- [Preparar el servidor](#1-preparar-el-servidor)
- [Crear la base de datos](#2-crear-la-base-de-datos)
- [Arrancar Spring Boot](#3-arrancar-spring-boot)
- [Arrancar Django](#4-arrancar-django)
- [Publicar las webs con HTTPS](#5-publicar-las-webs-con-https)
- [Conectar Android](#6-conectar-android)
- [Validar el despliegue](#7-validar-el-despliegue)
- [Operar y revertir](#8-operar-y-revertir)

## Qué vas a publicar

| Componente | Acceso | Función |
| --- | --- | --- |
| Web de usuarios y Android | `https://colab.example.org` | Nginx sirve la web y envía `/api/` a Spring, excepto las rutas internas de administración. |
| Web de administración | `https://admin-colab.example.org` | Solo desde la red de gestión. Nginx envía `/api/admin/` a Django. |
| Spring Boot | `127.0.0.1:8081` | API de usuarios, iconos de ambos portales y migraciones Flyway del esquema `usuario`. |
| Django con Gunicorn | `127.0.0.1:8000` | API de administración y migraciones del esquema `admin`. Delega el restablecimiento de contraseñas a Spring. |
| PostgreSQL | `127.0.0.1:5432` | Una base `colab` compartida, con dos esquemas y dos roles. |

> [!IMPORTANT]
> La revisión actual fija Django 4.2.16, una versión sin soporte de seguridad. Úsala solo en una red de pruebas aislada, con datos ficticios. Antes de publicar en Internet, actualiza Django a una [serie soportada](https://www.djangoproject.com/download/), verifica la compatibilidad con Django REST Framework, SimpleJWT y el controlador PostgreSQL, y fija el conjunto de dependencias probado, incluido Gunicorn. Rota cualquier credencial que haya quedado en el historial del repositorio.

## 1. Preparar el servidor

- [ ] Servidor Ubuntu 24.04 LTS, Bash y una cuenta con `sudo`.
- [ ] Java 21, Python 3.12 y PostgreSQL 16 en el servidor. Usa Node.js 24 LTS con npm en el equipo que compile las webs; Nginx no lo necesita para servirlas.
- [ ] Dos nombres DNS apuntando a la IP correcta. Reemplaza `colab.example.org` y `admin-colab.example.org` en todos los ejemplos.
- [ ] Cortafuegos: habilita `80` y `443` según el entorno, restringe SSH y **no expongas** `5432`, `8000` ni `8081`. En pruebas, limita el acceso a la red autorizada.
- [ ] Red o VPN de gestión para el panel. Más adelante sustituirás `10.8.0.0/24` por la red real.

Instala los paquetes y crea las cuentas de servicio. Ejecuta cada `useradd` solo si esa cuenta no existe.

```bash
sudo apt update
sudo apt install git curl rsync openjdk-21-jdk python3-venv \
  postgresql nginx certbot python3-certbot-nginx
sudo systemctl enable --now postgresql nginx
sudo useradd --system --user-group --home-dir /opt/colab \
  --shell /usr/sbin/nologin colab-usuario
sudo useradd --system --user-group --home-dir /opt/colab \
  --shell /usr/sbin/nologin colab-admin
sudo install -d -m 0755 /opt/colab /var/www/colab
sudo install -d -m 0750 -o root -g colab-usuario /opt/colab/backend
sudo install -d -m 0700 /etc/colab
```

Obtén la revisión aprobada en una carpeta propia, sin clonar ni compilar como `root`. Ajusta `REPO` a esa ruta y confirma qué commit vas a instalar. No copies archivos locales `.env`, `local.properties` ni bases de datos.

```bash
REPO="$HOME/Proyecto-Colab"
git -C "$REPO" rev-parse HEAD
```

## 2. Crear la base de datos

**Instalación nueva:** abre `sudo -u postgres psql -v ON_ERROR_STOP=1` y pega el siguiente bloque. `\password` pide las contraseñas de los roles de forma interactiva. Guárdalas en un gestor de secretos.

**Si ya existe la base:** no recrees sus esquemas. Haz una copia y comprueba los permisos y las migraciones en una réplica de pruebas.

```sql
CREATE ROLE colab_usuario LOGIN;
CREATE ROLE colab_admin LOGIN;
\password colab_usuario
\password colab_admin
CREATE DATABASE colab;
\connect colab
REVOKE CONNECT ON DATABASE colab FROM PUBLIC;
GRANT CONNECT ON DATABASE colab TO colab_usuario, colab_admin;
GRANT CREATE ON DATABASE colab TO colab_usuario;
GRANT CREATE ON DATABASE colab TO colab_admin;
CREATE SCHEMA usuario AUTHORIZATION colab_usuario;
CREATE SCHEMA admin AUTHORIZATION colab_admin;
GRANT USAGE ON SCHEMA usuario TO colab_admin;
\quit
```

**No revoques `CREATE` a `colab_admin`.** El [código de Django](../backend-admin/core/apps.py) ejecuta `CREATE SCHEMA IF NOT EXISTS admin` en cada conexión. PostgreSQL verifica el permiso aunque exista el esquema. Para retirar el permiso en una versión futura, elimina primero esa creación automática y aprovisiona el esquema antes de iniciar Django.

## 3. Arrancar Spring Boot

### Compilar el JAR

Usa Java 21. Este empaquetado no ejecuta la suite de Spring; prueba la revisión por separado con una base desechable, no con la de producción.

```bash
cd "$REPO/backend-usuario"
./mvnw -DskipTests package
sudo install -o root -g colab-usuario -m 0640 \
  target/backend-usuario-0.0.1-SNAPSHOT.jar /opt/colab/backend/usuario.jar
```

### Configurar las variables

Crea `/etc/colab/usuario.env` con propietario `root:root` y modo `0600`. Para un archivo **nuevo**, usa `sudo install -m 0600 /dev/null /etc/colab/usuario.env`; para editarlo, usa `sudoedit /etc/colab/usuario.env`. No ejecutes `install` si el archivo ya existe: lo vaciaría.

- Usa la contraseña que asignaste a `colab_usuario`. Define `SPRING_DATASOURCE_PASSWORD` para sobrescribir el YAML sin depender del valor de desarrollo.
- Genera un valor distinto para cada secreto. Por ejemplo, usa `python3 -c 'import secrets; print(secrets.token_hex(32))'` en una terminal privada y guárdalo de forma segura.
- Guarda la `ADMIN_API_KEY` para usar la misma en Django. No escribas valores reales en el repositorio.

```dotenv
SERVER_ADDRESS=127.0.0.1
SERVER_PORT=8081
SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:5432/colab
SPRING_DATASOURCE_USERNAME=colab_usuario
SPRING_DATASOURCE_PASSWORD=REEMPLAZAR_CON_CLAVE_COLAB_USUARIO
JWT_SECRET=REEMPLAZAR_CON_SECRETO_ALEATORIO_DE_32_BYTES_O_MAS
ADMIN_API_KEY=REEMPLAZAR_CON_CLAVE_COMPARTIDA
IA_PROVIDER=mock
```

### Instalar el servicio

Confirma con `/usr/bin/java -version` que se usa Java 21. Guarda la unidad en `/etc/systemd/system/colab-usuario.service`. Systemd lee el archivo de entorno; no cambies sus permisos para dar acceso a la cuenta del servicio.

```ini
[Unit]
Description=Colab - API de usuarios
After=network.target postgresql.service
Requires=postgresql.service

[Service]
User=colab-usuario
Group=colab-usuario
EnvironmentFile=/etc/colab/usuario.env
ExecStart=/usr/bin/java -jar /opt/colab/backend/usuario.jar
Restart=on-failure
RestartSec=5
NoNewPrivileges=true

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now colab-usuario
sudo journalctl -u colab-usuario -n 80 --no-pager
curl -fsS http://127.0.0.1:8081/iconos/devicon/java.svg -o /dev/null
```

### Dar acceso a Django a las tablas compartidas

Continúa cuando el icono responda y los logs confirmen las migraciones de Flyway (V1 a V15 en la revisión documentada). Flyway ejecuta los scripts; no los apliques a mano ni edites las migraciones ya registradas.

Abre `sudo -u postgres psql -v ON_ERROR_STOP=1 -d colab` y aplica estos permisos. El `REVOKE` retira el `CREATE` que Spring necesitó para V1; no afecta el permiso de Django. Si una versión añade tablas compartidas, revisa sus permisos antes de reabrir el panel.

```sql
-- Ejecutar con: sudo -u postgres psql -v ON_ERROR_STOP=1 -d colab
REVOKE CREATE ON DATABASE colab FROM colab_usuario;
GRANT SELECT ON usuario.usuario, usuario.usuario_habilidad,
  usuario.proyecto, usuario.proyecto_tecnologia TO colab_admin;
GRANT INSERT, UPDATE, DELETE, SELECT ON
  usuario.habilidad, usuario.tecnologia TO colab_admin;
GRANT UPDATE (bloqueada) ON usuario.usuario TO colab_admin;
GRANT USAGE ON SEQUENCE usuario.habilidad_id_seq,
  usuario.tecnologia_id_seq TO colab_admin;
```

**IA opcional.** Valida primero con `IA_PROVIDER=mock`. Para habilitar La BestIA, confirma el acceso autorizado a OpenWebUI y configura `IA_PROVIDER=real`, `OPENWEBUI_URL`, `USER_API_KEY` y `MODEL` en `/etc/colab/usuario.env`. Reinicia con `sudo systemctl restart colab-usuario` y prueba una planificación con datos ficticios.

## 4. Arrancar Django

### Preparar el entorno virtual

Para pruebas aisladas, instala las dependencias del repositorio y Gunicorn como se muestra abajo. Para producción, sustituye esa instalación por el archivo de dependencias con versiones fijas de la revisión aprobada. Ejecuta la suite de Django con `--settings=backend_admin.test_settings` antes de publicar. Usa Gunicorn, no `manage.py runserver`.

```bash
sudo install -d -m 0755 -o root -g root /opt/colab/backend-admin
sudo rsync -a --exclude='__pycache__/' "$REPO/backend-admin/backend_admin" \
  "$REPO/backend-admin/core" /opt/colab/backend-admin/
sudo install -m 0644 "$REPO/backend-admin/manage.py" \
  "$REPO/backend-admin/requirements.txt" /opt/colab/backend-admin/
sudo python3 -m venv /opt/colab/backend-admin/.venv
VENV=/opt/colab/backend-admin/.venv
# Solo revisión aislada: para producción, use el archivo bloqueado aprobado.
sudo "$VENV/bin/python" -m pip install \
  -r /opt/colab/backend-admin/requirements.txt gunicorn
sudo "$VENV/bin/python" -m pip check
```

### Configurar Django para HTTPS

Crea `/etc/colab/admin.env` con propietario `root:root` y modo `0600`, igual que el archivo de Spring. Ajusta estos valores:

- `DJANGO_ALLOWED_HOSTS`: dominio del panel, sin protocolo ni puerto.
- `DB_PASSWORD`: contraseña del rol `colab_admin` en la misma base `colab`.
- `ADMIN_API_KEY`: exactamente la misma que en `usuario.env`.
- `DJANGO_SECRET_KEY`: distinta de `JWT_SECRET` y de la clave compartida.

```dotenv
DJANGO_SETTINGS_MODULE=backend_admin.production
DJANGO_DEBUG=false
DJANGO_ALLOWED_HOSTS=admin-colab.example.org
DJANGO_SECRET_KEY=REEMPLAZAR_CON_SECRETO_PROPIO_DE_DJANGO
DB_NAME=colab
DB_USER=colab_admin
DB_PASSWORD=REEMPLAZAR_CON_CLAVE_COLAB_ADMIN
DB_HOST=127.0.0.1
DB_PORT=5432
BACKEND_USUARIO_URL=http://127.0.0.1:8081
ADMIN_API_KEY=REEMPLAZAR_CON_MISMA_CLAVE_COMPARTIDA
```

Crea `/opt/colab/backend-admin/backend_admin/production.py` sin secretos. La cabecera de HTTPS solo es confiable porque Gunicorn escucha en loopback y Nginx la sobrescribe. Esta guía publica `web-admin`, no la interfaz nativa de Django (`/admin/`); por eso no se usa `collectstatic`.

```python
from .settings import *

SECURE_PROXY_SSL_HEADER = ("HTTP_X_FORWARDED_PROTO", "https")
SECURE_SSL_REDIRECT = True
SESSION_COOKIE_SECURE = True
CSRF_COOKIE_SECURE = True
SECURE_HSTS_SECONDS = 3600
SECURE_CONTENT_TYPE_NOSNIFF = True
X_FRAME_OPTIONS = "DENY"
```

### Migrar y crear el administrador

Confirma que la conexión apunta a la base correcta antes de migrar. La función usa el mismo entorno que tendrá el servicio. Revisa los avisos de `check --deploy` antes de publicar.

```bash
django_manage() {
  sudo systemd-run --wait --pty --collect \
    --uid=colab-admin --gid=colab-admin \
    --property=EnvironmentFile=/etc/colab/admin.env \
    --working-directory=/opt/colab/backend-admin \
    /opt/colab/backend-admin/.venv/bin/python manage.py "$@"
}
django_manage migrate
django_manage check --deploy
```

Si todavía no existe una cuenta administradora, ejecuta `django_manage createsuperuser` en esa misma terminal. Introduce un correo como nombre de usuario. No ejecutes `seed_datos` en producción.

### Instalar el servicio

Guarda la unidad en `/etc/systemd/system/colab-admin.service`. Dos trabajadores de Gunicorn son un punto de partida; ajusta según carga y memoria.

```ini
[Unit]
Description=Colab - API de administracion
After=postgresql.service colab-usuario.service
Requires=postgresql.service

[Service]
User=colab-admin
Group=colab-admin
WorkingDirectory=/opt/colab/backend-admin
EnvironmentFile=/etc/colab/admin.env
ExecStart=/opt/colab/backend-admin/.venv/bin/gunicorn \
  --bind 127.0.0.1:8000 --workers 2 backend_admin.wsgi:application
Restart=on-failure
RestartSec=5
NoNewPrivileges=true

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now colab-admin
sudo journalctl -u colab-admin -n 80 --no-pager
```

## 5. Publicar las webs con HTTPS

### Compilar y copiar las webs

Compila ambas webs con npm. `VITE_API_URL=` se deja vacío **a propósito**: así la web de usuarios llama a la API en su propio dominio. `VITE_API_PROXY_TARGET` y `VITE_ICONOS_PROXY_TARGET` no configuran Nginx. Nunca pongas secretos en variables `VITE_*`.

```bash
(cd "$REPO/web-usuario" && npm ci && VITE_API_URL= npm run build)
(cd "$REPO/web-admin" && npm ci && npm run build)
```

Nginx sirve los archivos de `dist`; no uses `vite preview`. Si compilaste fuera del servidor, transfiere las carpetas por separado y ajusta `WEB_USUARIO` y `WEB_ADMIN` a sus rutas en el servidor.

> [!CAUTION]
> Revisa las rutas antes de usar `rsync --delete`: elimina del destino los archivos que no estén en la compilación nueva. En actualizaciones, usa una ventana de mantenimiento o publica con directorios por versión y un enlace simbólico para no mezclar compilaciones.

```bash
# Rutas de ejemplo si compilaste en el servidor.
WEB_USUARIO="$REPO/web-usuario/dist"
WEB_ADMIN="$REPO/web-admin/dist"

test -s "$WEB_USUARIO/index.html" && test -s "$WEB_ADMIN/index.html" && \
  sudo rsync -a --delete "$WEB_USUARIO/" /var/www/colab/usuario/ && \
  sudo rsync -a --delete "$WEB_ADMIN/" /var/www/colab/admin/
```

### Emitir el certificado antes de habilitar las API

No publiques sesiones ni credenciales por HTTP. Para emitir el certificado con Certbot mediante validación HTTP, ambos dominios deben resolver al servidor y aceptar conexiones por el puerto `80`. Si el entorno está aislado, usa certificados de la institución o validación DNS autorizada.

Crea `/etc/nginx/sites-available/colab` con este bloque temporal. Usa los dominios reales también en el comando de Certbot.

```nginx
server {
    listen 80;
    server_name colab.example.org admin-colab.example.org;
    location / { return 404; }
}
```

```bash
sudo ln -s /etc/nginx/sites-available/colab /etc/nginx/sites-enabled/colab
sudo nginx -t && sudo systemctl reload nginx
sudo certbot certonly --nginx --cert-name colab \
  -d colab.example.org -d admin-colab.example.org
```

### Activar el sitio definitivo

Reemplaza el bloque temporal en `/etc/nginx/sites-available/colab`. Antes de recargar:

- Ajusta las rutas de los certificados si usaste otro nombre. `sudo certbot certificates` muestra las rutas emitidas por Certbot.
- Cambia `10.8.0.0/24` por la red de gestión que Nginx ve como origen. Conserva `deny all` al final de la lista.
- Si el DNS publica IPv6, configura también las escuchas `[::]:80` y `[::]:443 ssl` en los bloques correspondientes.
- No añadas una barra al final de `proxy_pass`: los backends necesitan recibir la ruta original. El bloque público no expone la API interna de Spring y el panel no publica el `/admin/` nativo de Django.

```nginx
server {
    listen 80;
    server_name colab.example.org admin-colab.example.org;
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl;
    server_name colab.example.org;
    ssl_certificate /etc/letsencrypt/live/colab/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/colab/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    root /var/www/colab/usuario;

    location = /api/admin { return 404; }
    location ^~ /api/admin/ { return 404; }
    location ^~ /api/ {
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 120s;
        proxy_pass http://127.0.0.1:8081;
    }
    location ^~ /iconos/devicon/ { proxy_pass http://127.0.0.1:8081; }
    location / { try_files $uri $uri/ /index.html; }
}

server {
    listen 443 ssl;
    server_name admin-colab.example.org;
    ssl_certificate /etc/letsencrypt/live/colab/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/colab/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    root /var/www/colab/admin;
    allow 127.0.0.1;
    allow 10.8.0.0/24;
    deny all;

    location = /admin { return 404; }
    location ^~ /admin/ { return 404; }
    location = /api { return 404; }
    location ^~ /api/ { return 404; }
    location ^~ /api/admin/ {
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_pass http://127.0.0.1:8000;
    }
    location ^~ /iconos/devicon/ { proxy_pass http://127.0.0.1:8081; }
    location / { try_files $uri $uri/ /index.html; }
}
```

```bash
sudo nginx -t && sudo systemctl reload nginx
sudo certbot renew --dry-run
```

Si usas Certbot, confirma que la renovación esté programada y que Nginx se recargue al renovar. Si falta el gancho, guarda este script en `/etc/letsencrypt/renewal-hooks/deploy/reload-nginx` y dale permiso de ejecución con `sudo chmod 755 /etc/letsencrypt/renewal-hooks/deploy/reload-nginx`:

```sh
#!/bin/sh
systemctl reload nginx
```

## 6. Conectar Android

Android se compila y distribuye por separado; no se instala en el servidor.

1. En `app-movil/local.properties`, conserva `sdk.dir` y añade `base.url=https://colab.example.org/`. Usa el dominio público real y conserva la barra final.
2. Instala SDK 37 y usa JDK 17 o superior. En un clon limpio falta `app-movil/gradle/wrapper/gradle-wrapper.jar`: recupéralo de un wrapper generado con la distribución oficial de Gradle 9.5.0 y comprueba el [SHA-256 oficial](https://gradle.org/release-checksums/).
3. Deshabilita HTTP en claro en la variante de publicación; el manifiesto actual lo permite para desarrollo. Genera un APK o AAB firmado en Android Studio con **Build → Generate Signed Bundle / APK**. Guarda la llave de firma fuera del repositorio.
4. Prueba la conexión HTTPS en un dispositivo real con una red distinta a la del servidor. El proyecto declara Android 7.0 (API 24) como mínimo.

## 7. Validar el despliegue

### Comprobar las rutas HTTPS

Usa los dominios reales. El último comando se ejecuta **en el servidor**, porque `--resolve` dirige la petición a su loopback manteniendo el nombre del certificado. Si pruebas desde otro equipo de la red de gestión, omite `--resolve` y su argumento.

```bash
curl -sS -o /dev/null -w '%{http_code}\n' https://colab.example.org/
curl -sS -o /dev/null -w '%{http_code}\n' https://colab.example.org/login
curl -sS -o /dev/null -w '%{http_code}\n' \
  https://colab.example.org/iconos/devicon/java.svg
curl -sS -o /dev/null -w '%{http_code}\n' \
  https://colab.example.org/api/admin/usuarios/
curl -sS -o /dev/null -w '%{http_code}\n' \
  --resolve admin-colab.example.org:443:127.0.0.1 \
  https://admin-colab.example.org/api/admin/usuarios/
```

| Resultado esperado | Qué confirma |
| --- | --- |
| `200`, `200`, `200` | Web principal, recarga de `/login` y descarga de un icono desde Spring. |
| `404` | La ruta administrativa no está disponible en el dominio de usuarios. |
| `401` | La API de Django responde en el dominio de gestión, pero exige autenticación. |

### Probar con cuentas ficticias

- [ ] Registra un usuario, inicia sesión, crea un proyecto y genera una planificación.
- [ ] Entra al panel, consulta usuarios y crea y elimina un elemento de catálogo sin asociaciones.
- [ ] Restablece la contraseña de la cuenta de prueba desde el panel e inicia sesión con ella en Android.
- [ ] Recarga una ruta interna de cada web y comprueba que no devuelve un `404`.
- [ ] Desde fuera de la red de gestión, comprueba que el panel rechaza el acceso.

**Alcance de las pruebas:** se compilaron ambas webs y se empaquetó Spring con Java 21 sin ejecutar su suite completa. Pasaron 16 pruebas aisladas de Django con SQLite. En PostgreSQL 18 local se probaron las 15 migraciones Flyway, las migraciones de Django y las operaciones de inicio de sesión, catálogo, bloqueo y restablecimiento de contraseña. **Pendiente en preproducción:** instalación completa en Ubuntu con PostgreSQL 16, systemd, Nginx y TLS, más las pruebas del APK y de la IA real si se va a usar.

## 8. Operar y revertir

### Diagnóstico rápido

| Síntoma | Revisa |
| --- | --- |
| `502` de Nginx | Estado de los servicios (`systemctl status colab-usuario colab-admin`), sus logs (`journalctl -u colab-usuario -u colab-admin`) y `/var/log/nginx/error.log`. |
| `400` en el panel | La cabecera `Host` que pasa Nginx y `DJANGO_ALLOWED_HOSTS`. |
| La API devuelve HTML | Los bloques `location`, el orden de las rutas y que Nginx conserve la URI al reenviar. |
| No se restablece la contraseña | Los logs de ambos backends, `BACKEND_USUARIO_URL` y que `ADMIN_API_KEY` coincida sin imprimirla. |
| No se puede editar un catálogo | Los permisos del rol `colab_admin` sobre las tablas y secuencias del esquema `usuario`. |

### Hacer una copia antes de actualizar

- Guarda el JAR anterior, las dos compilaciones web, el código y dependencias de Django, las unidades y la configuración de Nginx. Protege los secretos por separado.
- La copia de la base `colab` incluye ambos esquemas, pero no los roles ni sus credenciales. Conserva copias cifradas fuera del servidor y prueba la restauración en una base aislada con los roles correspondientes.

```bash
umask 077
COPIA="$HOME/colab-$(date +%Y%m%d-%H%M%S).dump"
sudo -u postgres pg_dump -Fc colab > "$COPIA"
pg_restore --list "$COPIA" | head
```

### Volver a la versión anterior

| Si… | Haz esto |
| --- | --- |
| No cambió el esquema | Recupera todos los artefactos compatibles de la versión anterior, reinicia y repite las pruebas HTTPS y funcionales. |
| Cambió el esquema | Detén las escrituras. Decide entre corregir la instalación actual o restaurar la copia en una base separada, validarla y redirigir **ambos** backends. |

Volver al JAR anterior no deshace las migraciones. Restaurar una copia puede perder los cambios posteriores a ella: evalúa ese impacto antes de intervenir.

Documentación técnica: [despliegue de Django](https://docs.djangoproject.com/en/5.2/howto/deployment/checklist/) · [proxy Nginx](https://nginx.org/en/docs/http/ngx_http_proxy_module.html) · [Certbot](https://eff-certbot.readthedocs.io/en/stable/using.html) · [copias PostgreSQL](https://www.postgresql.org/docs/16/app-pgdump.html).