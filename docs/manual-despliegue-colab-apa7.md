# Manual de despliegue de Colab en un servidor Linux

Este manual explica cómo poner en servicio Colab, una aplicación académica de planificación de proyectos, en un servidor con Ubuntu 24.04 LTS. Cubre las dos aplicaciones web, sus API, una base PostgreSQL compartida y la configuración del cliente Android. Los comandos de servidor están escritos para Bash y presuponen una cuenta operadora con `sudo`. Sustituya `colab.example.org`, `admin-colab.example.org` y las credenciales de ejemplo por valores del entorno. Use únicamente un servidor y dominios que esté autorizado a administrar.

La guía se basa en el código local revisado el 1 de diciembre de 2026, con `95df684` como último commit y los cambios locales que ya estaban presentes. La presentación sigue el formato estudiantil APA 7; los bloques de comandos usan un estilo monoespaciado y más compacto para conservar su legibilidad (American Psychological Association, 2024).

## Arquitectura y requisitos previos

Nginx escucha públicamente en HTTPS y publica dos aplicaciones React/Vite: la de usuarios en `colab.example.org` y la de administración en `admin-colab.example.org`, que debe restringirse a la red de gestión. Cada web usa sus llamadas API en el mismo origen. Nginx envía `/api/` del sitio de usuarios a Spring Boot (`127.0.0.1:8081`), `/api/admin/` del sitio de administración a Django/Gunicorn (`127.0.0.1:8000`) y `/iconos/devicon/` de ambos sitios a Spring. El cliente Android usa el sitio de usuarios.

PostgreSQL escucha en el equipo local (`127.0.0.1:5432`) y aloja la base `colab`. Flyway, ejecutado al arrancar Spring, administra el esquema `usuario`. Django administra `admin` y consulta tablas del primer esquema mediante modelos no gestionados. El restablecimiento de contraseña se delega de Django a Spring por una ruta interna y usa una clave compartida (Equipo del Proyecto Colab, 2026).

**Antes de publicar en Internet.** El repositorio fija Django 4.2.16, cuya serie terminó el soporte de seguridad el 7 de abril de 2026. Despliegue la revisión actual solo en una red de pruebas aislada y con datos ficticios. Para producción, prepare una revisión con el último parche de una serie soportada, por ejemplo Django 5.2 LTS, valide Django REST Framework, SimpleJWT y el controlador PostgreSQL con esa versión, revise las demás dependencias y congele el conjunto probado, incluido Gunicorn. Sustituya o rote cualquier credencial que ya haya estado en el repositorio. Actualizar la configuración no elimina los secretos del historial (Django Software Foundation, s. f.-a, s. f.-b).

## Preparación del servidor y de PostgreSQL

Reserve dos nombres DNS y configure los registros correspondientes a las IP que realmente atiende el servidor. En producción, habilite 80 y 443 para el acceso web y la emisión del certificado; durante las pruebas, limite el acceso a la red autorizada. Limite también SSH al origen autorizado. No publique 5432, 8000 ni 8081. Use Java 21, Python 3.12 y PostgreSQL 16 en Ubuntu 24.04, y Node.js 24 LTS con npm en el equipo de compilación web. El repositorio incluye Maven Wrapper; Node.js no es necesario para servir las webs ya compiladas (Canonical, s. f.; OpenJS Foundation, s. f.).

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

Ejecute cada `useradd` solo si la cuenta correspondiente no existe. Como operador, obtenga la revisión aprobada en una carpeta de trabajo propia; no clone ni compile como `root`. Los ejemplos posteriores usan la variable `REPO` apuntando a esa copia, por ejemplo `REPO="$HOME/Proyecto-Colab"`. No copie archivos locales `.env`, `local.properties` ni copias de bases de datos. Identifique la revisión que va a desplegar con `git -C "$REPO" rev-parse HEAD`.

Para una instalación nueva, abra `sudo -u postgres psql -v ON_ERROR_STOP=1` y ejecute los comandos siguientes. `\password` solicita cada contraseña sin incluirla en el comando. Guárdelas en el gestor de secretos aprobado. Si ya existe una base, no recree los esquemas: haga una copia y adapte propietarios, permisos y migraciones en una réplica de pruebas.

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

En la revisión actual, Django ejecuta `CREATE SCHEMA IF NOT EXISTS admin` al abrir cada conexión PostgreSQL. Aunque el esquema exista, PostgreSQL comprueba el permiso `CREATE` sobre la base. No revoque ese permiso a `colab_admin` tras migrar. Para quitarlo en una revisión futura, retire primero esa creación automática de `backend-admin/core/apps.py` y aprovisione el esquema antes de iniciar Django.

## Backend de usuarios: Spring Boot y Flyway

Desde la revisión aprobada, genere el JAR con Java 21. Para ejecutar la suite completa utilice una base desechable: algunas pruebas de Spring requieren PostgreSQL. No ejecute pruebas de integración sobre la base de producción. El comando de empaquetado omite su ejecución; no sustituye la validación de la revisión.

```bash
cd "$REPO/backend-usuario"
./mvnw -DskipTests package
sudo install -o root -g colab-usuario -m 0640 \
  target/backend-usuario-0.0.1-SNAPSHOT.jar /opt/colab/backend/usuario.jar
```

Cree `/etc/colab/usuario.env` con propietario `root:root` y modo `0600`. Para crearlo como archivo nuevo puede usar `sudo install -m 0600 /dev/null /etc/colab/usuario.env` y luego `sudoedit /etc/colab/usuario.env`. No ejecute `install` sobre un archivo de secretos existente: lo reemplazaría. Genere cada secreto por separado, por ejemplo con `python3 -c 'import secrets; print(secrets.token_hex(32))'` en una terminal privada. Defina explícitamente la contraseña JDBC: el estado local y la versión en Git del YAML no usan la misma configuración por defecto. La variable `SPRING_DATASOURCE_PASSWORD` prevalece sobre el YAML en ambos casos (Spring, s. f.).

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

Guarde la siguiente unidad como `/etc/systemd/system/colab-usuario.service`. Use `java -version` para confirmar que `/usr/bin/java` corresponde a Java 21. El archivo de entorno lo carga systemd, por lo que no es necesario dar acceso de lectura al usuario de servicio (systemd Project, s. f.).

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

Continúe cuando el JAR esté en escucha y Flyway haya terminado sin errores. La revisión incluye migraciones V1 a V15. V1 necesita temporalmente `CREATE` en la base para ejecutar `CREATE SCHEMA IF NOT EXISTS`, aun con el esquema precreado. Revoque ese permiso después de confirmar las migraciones: la cuenta conservará la propiedad de `usuario`. No ejecute los scripts SQL manualmente, ni borre el historial de Flyway o modifique migraciones ya aplicadas. Ajuste los permisos de Django después de que existan las tablas. Si una versión nueva añade objetos que Django deba gestionar, revise y aplique permisos a esos objetos antes de reabrir el panel.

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

Mantenga `IA_PROVIDER=mock` para las primeras comprobaciones: genera una planificación simulada sin depender de la red institucional. Para usar La BestIA, confirme que el servidor tenga acceso autorizado a OpenWebUI y configure `IA_PROVIDER=real`, `OPENWEBUI_URL`, `USER_API_KEY` y `MODEL` en `/etc/colab/usuario.env`. Reinicie Spring y genere una planificación de prueba. No publique OpenWebUI ni envíe datos reales hasta contar con autorización para ese uso.

## Backend de administración: Django y Gunicorn

Construya el entorno virtual en una ruta fija. Copie solo los archivos fuente requeridos. Para la revisión aislada, instale las dependencias del repositorio más Gunicorn y registre las versiones resueltas; para producción, instale desde el archivo bloqueado de la revisión aprobada. Ejecute `pip check` y la suite Django con `backend_admin.test_settings` antes de publicar. No use `manage.py runserver` como servicio (Django Software Foundation, s. f.-a).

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

Cree `/etc/colab/admin.env` como `root:root`, modo `0600`, con los valores siguientes. `ADMIN_API_KEY` debe ser idéntica a la de Spring; `DJANGO_SECRET_KEY` debe ser distinta de `JWT_SECRET`. Django y Spring apuntan a la misma base, pero usan cuentas de base de datos distintas. La configuración `DJANGO_ALLOWED_HOSTS` recibe nombres, sin protocolo ni puerto.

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

Cree `/opt/colab/backend-admin/backend_admin/production.py` como archivo de configuración del servidor. No ponga secretos ahí. Confíe en la cabecera de HTTPS solo porque Gunicorn escucha en loopback y Nginx la sobrescribe, en vez de aceptar la que envíe el cliente. La interfaz nativa de Django en `/admin/` no se publica en este diseño; por eso no hace falta servir sus archivos con `collectstatic`. La interfaz de gestión de esta guía es `web-admin` (Django Software Foundation, s. f.-a).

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

Ejecute los comandos de gestión con la misma configuración que usará el servicio. La función siguiente utiliza una terminal para los comandos interactivos. Revise los avisos de `check --deploy` antes de publicar. `createsuperuser` se ejecuta una vez: ingrese un correo válido como nombre de usuario, porque el panel lo envía a SimpleJWT como `username`. No ejecute `seed_datos` en producción.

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
django_manage createsuperuser
```

Guarde como `/etc/systemd/system/colab-admin.service` y habilite el servicio. Use dos trabajadores como punto de partida de pruebas; ajuste según memoria, carga y tiempos observados.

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

## Frontends React y proxy Nginx

En el equipo de compilación, ejecute los siguientes comandos. No establezca `VITE_API_URL` en una dirección distinta: dejarla vacía conserva las rutas relativas. Las variables `VITE_API_PROXY_TARGET` y `VITE_ICONOS_PROXY_TARGET` no configuran el proxy de producción; pertenecen a Vite. No incluya secretos en variables `VITE_*`. Sirva el resultado estático de `dist`, no `vite preview` (Vite, s. f.).

```bash
(cd "$REPO/web-usuario" && npm ci && VITE_API_URL= npm run build)
(cd "$REPO/web-admin" && npm ci && npm run build)
```

Transfiera ambos `dist` al servidor en directorios separados si compiló en otro equipo. En los ejemplos, `WEB_USUARIO` y `WEB_ADMIN` apuntan a esas carpetas; si compiló en el servidor, asigne `WEB_USUARIO="$REPO/web-usuario/dist"` y `WEB_ADMIN="$REPO/web-admin/dist"`. Revise ambas rutas antes de usar `--delete`, que elimina del destino los archivos ausentes en el nuevo build. En actualizaciones, use una ventana de mantenimiento o publique con directorios de versión y un enlace simbólico para evitar combinar archivos de builds distintos.

```bash
test -s "$WEB_USUARIO/index.html" && test -s "$WEB_ADMIN/index.html" && \
  sudo rsync -a --delete "$WEB_USUARIO/" /var/www/colab/usuario/ && \
  sudo rsync -a --delete "$WEB_ADMIN/" /var/www/colab/admin/
```

**TLS antes de habilitar las API.** Cree `/etc/nginx/sites-available/colab` primero con el bloque siguiente. Sustituya los dos nombres de ejemplo en todos los comandos y configuraciones. No publique credenciales o sesiones sobre HTTP. Si el servidor de pruebas no es accesible desde Internet, use certificados de la entidad o una validación DNS autorizada, no el desafío HTTP de este ejemplo (Electronic Frontier Foundation, s. f.).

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

Si emitió el certificado con otro nombre, ajuste las rutas con `sudo certbot certificates`. Reemplace el bloque temporal por la configuración siguiente. Agregue `listen [::]:80;` y `listen [::]:443 ssl;` a los servidores que correspondan si el DNS publica IPv6. Reemplace `10.8.0.0/24` por la red de gestión real que Nginx ve como origen. El ejemplo mantiene Django `/admin/` y la API interna de Spring fuera del acceso público. No agregue una barra a `proxy_pass`: se necesita conservar cada ruta original (NGINX, s. f.).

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

Verifique que esté habilitada la renovación programada y que Nginx se recargue después de renovar el certificado. Si la instalación no tiene un gancho de despliegue, cree el archivo ejecutable `/etc/letsencrypt/renewal-hooks/deploy/reload-nginx` con `#!/bin/sh` en la primera línea y `systemctl reload nginx` en la segunda. Mantenga controladas las configuraciones DNS y del cortafuegos al cambiar de servidor (Electronic Frontier Foundation, s. f.).

## Cliente Android

Android no se ejecuta en el servidor: se compila y distribuye como cliente. En `app-movil/local.properties`, conserve `sdk.dir` y añada `base.url=https://colab.example.org/`, con barra final. La compilación actual usa SDK 37 y declara Android 7.0 (API 24) como mínimo. Instale el SDK 37 con el SDK Manager; Android Gradle Plugin 9.3 requiere JDK 17 como mínimo. En un clon limpio, restaure `app-movil/gradle/wrapper/gradle-wrapper.jar` a partir de un wrapper generado con la distribución oficial Gradle 9.5.0 y compare su SHA-256 con la referencia oficial: el repositorio contiene los scripts y las propiedades del wrapper, pero no el JAR necesario para iniciarlo (Android Developers, 2026b; Gradle, s. f.).

Sincronice el proyecto en Android Studio y genere el APK o AAB firmado mediante **Build > Generate Signed Bundle / APK**, o con un proceso de CI equivalente. Guarde la llave de firma fuera del repositorio. Antes de distribuir, verifique que el build de publicación no permita HTTP en claro: el manifiesto revisado lo permite para desarrollo, por lo que debe deshabilitarse en la variante de publicación. Pruebe desde un dispositivo real con una red distinta a la del servidor y no use el puerto interno como URL (Android Developers, 2026a; Equipo del Proyecto Colab, 2026).

## Validación, operación y reversión

Compruebe la publicación desde la red autorizada, sustituyendo los nombres de ejemplo. Los cinco GET deben devolver, en orden, `200`, `200`, `200`, `404` y `401`. El último comando usa el certificado y el nombre del panel, pero conecta a Nginx por loopback; desde un equipo remoto de gestión, ejecute el GET sin `--resolve`.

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

Complete estas pruebas con cuentas y datos ficticios: registrar un usuario, iniciar sesión, crear un proyecto y generar una planificación; entrar al panel, consultar usuarios, crear y eliminar un elemento de catálogo sin asociaciones y restablecer la contraseña de una cuenta de prueba; luego iniciar sesión con la nueva contraseña desde el cliente Android. Recargue una ruta interna de cada web y compruebe que el navegador muestra la aplicación, no un 404. Desde fuera de la red de gestión, el panel debe rechazar el acceso.

**Diagnóstico.** Un `502` de Nginx suele indicar que el servicio no escucha o está caído: consulte `systemctl status`, `journalctl -u colab-usuario`, `journalctl -u colab-admin` y `/var/log/nginx/error.log`. Si el portal de administración devuelve `400`, revise el `Host` y `DJANGO_ALLOWED_HOSTS`. Si una llamada API devuelve HTML, confirme el bloque `location` y que la URI llega al backend correcto. Si falla el restablecimiento, revise los registros de ambos backends, `BACKEND_USUARIO_URL` y la coincidencia de la clave compartida sin imprimir su valor. Si falla el catálogo, compruebe tanto los permisos de tabla como los de secuencia.

**Copias y reversión.** Antes de una actualización, guarde el JAR anterior, los dos builds web, el código y dependencias de Django, las unidades y la configuración de Nginx. Proteja los secretos por separado. En el servidor de base de datos, una copia lógica de `colab` incluye los dos esquemas; los roles y sus credenciales se administran aparte. Conserve copias cifradas fuera del servidor y pruebe restaurarlas en una base aislada con los roles correspondientes (PostgreSQL Global Development Group, s. f.).

```bash
umask 077
COPIA="$HOME/colab-$(date +%Y%m%d-%H%M%S).dump"
sudo -u postgres pg_dump -Fc colab > "$COPIA"
pg_restore --list "$COPIA" | head
```

Si falla una actualización sin cambios de esquema, recupere todos los artefactos compatibles de la versión anterior, reinicie los servicios y repita las pruebas. Si cambiaron los esquemas, detenga escrituras y decida entre corregir hacia adelante o restaurar la copia probada a una base separada, validarla y redirigir ambos backends. Volver al JAR anterior no deshace migraciones y restaurar puede perder cambios posteriores a la copia; comuníquelo antes de intervenir.

**Alcance de la verificación del manual.** Se comprobaron localmente los dos builds Vite, el empaquetado Maven con Java 21 sin ejecutar la suite de Spring y 16 pruebas de Django con la configuración aislada SQLite del repositorio. En una instancia desechable de PostgreSQL 18 se comprobaron las 15 migraciones Flyway, las migraciones de Django y sus operaciones de inicio de sesión, catálogo, bloqueo y restablecimiento de contraseña a través de Spring. No se instaló el conjunto en un VPS ni se comprobaron PostgreSQL 16, Nginx, systemd, TLS, el APK ni la IA real en el entorno de destino. Complete esas pruebas en preproducción antes de abrir el servicio.

<!-- pagebreak -->

## Referencias

American Psychological Association. (2024, noviembre). *Paper format*. https://apastyle.apa.org/style-grammar-guidelines/paper-format

Android Developers. (2026a, 6 de marzo). *Sign your app*. https://developer.android.com/studio/publish/app-signing

Android Developers. (2026b, 27 de noviembre). *Android Gradle plugin 9.3.0 (July 2026)*. https://developer.android.com/build/releases/agp-9-3-0-release-notes

Canonical. (s. f.). *Ubuntu 24.04 LTS release notes*. https://documentation.ubuntu.com/release-notes/24.04/

Django Software Foundation. (s. f.-a). *Deployment checklist*. https://docs.djangoproject.com/en/5.2/howto/deployment/checklist/

Django Software Foundation. (s. f.-b). *Download Django*. Recuperado el 1 de diciembre de 2026, de https://www.djangoproject.com/download/

Electronic Frontier Foundation. (s. f.). *Certbot user guide*. https://eff-certbot.readthedocs.io/en/stable/using.html

Equipo del Proyecto Colab. (2026). *Proyecto Colab* (revisión base 95df684) [Código fuente no publicado]. Archivos revisados: `backend-usuario/pom.xml`, `backend-usuario/src/main/resources/application.yml`, `backend-admin/backend_admin/settings.py`, `backend-admin/backend_admin/urls.py`, `web-usuario/vite.config.js`, `web-admin/vite.config.js` y `app-movil/app/build.gradle.kts`.

Gradle. (s. f.). *Gradle distribution and wrapper JAR checksum reference*. https://gradle.org/release-checksums/

NGINX. (s. f.). *Module ngx_http_proxy_module*. https://nginx.org/en/docs/http/ngx_http_proxy_module.html

OpenJS Foundation. (s. f.). *Node.js releases*. Recuperado el 1 de diciembre de 2026, de https://nodejs.org/en/about/previous-releases

PostgreSQL Global Development Group. (s. f.). *pg_dump*. https://www.postgresql.org/docs/16/app-pgdump.html

Spring. (s. f.). *Externalized configuration*. https://docs.spring.io/spring-boot/4.1/reference/features/external-config.html

systemd Project. (s. f.). *systemd.exec*. https://www.freedesktop.org/software/systemd/man/latest/systemd.exec.html

Vite. (s. f.). *Deploying a static site*. https://vite.dev/guide/static-deploy.html