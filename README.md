# API de rutas de montaña

API REST en Spring Boot 3.3.5 y Java 17 para gestionar rutas de montaña. Usa MySQL para guardar los datos y springdoc-openapi para publicar Swagger UI. Este repositorio contiene el **backend**; el cliente web `cliente-rutas` es un proyecto aparte.

## Qué necesitas

- Una cuenta de GitHub y otra de Railway.
- MySQL Workbench para ejecutar el script SQL en una base de datos nueva.
- Para probar en local: MySQL 8 o posterior y, si usas el Dockerfile, Docker Desktop. Para ejecutar Maven sin Docker necesitas JDK 17 o posterior y Maven.

Archivos importantes: [`Dockerfile`](Dockerfile), [`application.properties`](src/main/resources/application.properties) y [`sql/rutas_db.sql`](sql/rutas_db.sql).

## Variables de entorno de la API

| Variable | Uso | Valor de ejemplo |
| --- | --- | --- |
| `DB_URL` | URL JDBC de la base de datos | `jdbc:mysql://localhost:3306/rutas_db` |
| `DB_USER` | Usuario de MySQL | El usuario de tu propia base de datos |
| `DB_PASSWORD` | Contraseña de MySQL | Configúrala solo en tu equipo o en Railway |
| `PORT` | Puerto HTTP de Spring Boot | Opcional en local; por defecto `8081`. Railway lo proporciona al ejecutar el servicio. |

Spring Boot lee estas variables en `src/main/resources/application.properties`. Las tablas **no** se crean al arrancar: `spring.jpa.hibernate.ddl-auto=none`.

## 1. Crear la base de datos y cargar datos

### En tu ordenador

1. Arranca MySQL y conecta MySQL Workbench a tu servidor local.
2. Abre `sql/rutas_db.sql` en Workbench y ejecútalo (icono del rayo).
3. El script crea el esquema `rutas_db`, la tabla `rutas` y diez rutas de ejemplo. Comprueba el resultado con `SELECT * FROM rutas_db.rutas;`.

**Atención:** el script contiene `DROP TABLE IF EXISTS rutas`. Úsalo solo para inicializar una base nueva o cuando quieras borrar las rutas existentes.

### En Railway

1. Crea un proyecto en Railway y añade el servicio oficial **MySQL**. Para seguir literalmente los ejemplos de este README, ponle el nombre `rutas_db`. Espera a que aparezca como activo.
2. Para ejecutar el SQL desde tu ordenador, abre el servicio MySQL → **Settings → Networking → Public Networking → TCP Proxy**. Indica el puerto interno `3306`, revisa los cambios pendientes y pulsa **Deploy**.
3. En MySQL Workbench, crea una conexión **Standard (TCP/IP)**. Usa el dominio y el puerto **públicos del proxy** que muestra Railway (el puerto público normalmente no es 3306). El usuario y la contraseña son los valores de `MYSQLUSER` y `MYSQLPASSWORD` del servicio MySQL. Deja **Default Schema** vacío.
4. Pulsa **Test Connection**, abre `sql/rutas_db.sql` y ejecútalo. Comprueba `SELECT * FROM rutas_db.rutas;`.

El dominio privado `*.railway.internal` sirve para comunicar servicios dentro de Railway; Workbench, desde tu ordenador, necesita el dominio y el puerto del TCP Proxy. Puedes quitar el proxy después de cargar los datos si no necesitas acceso externo a MySQL. [Guía de MySQL en Railway](https://docs.railway.com/databases/mysql).

## 2. Desplegar la API en Railway

1. Bifurca este repositorio en tu cuenta de GitHub. En Railway, crea un servicio desde **GitHub Repo** y selecciona la rama `main`. Si Railway ofrece **Add Variables**, elige esa opción antes del primer despliegue. Si el primer intento arranca sin variables y falla, configúralas en el paso siguiente y vuelve a desplegar. Railway puede construir la aplicación con el `Dockerfile` de la raíz; comprueba en los logs de compilación que se detectó. [Guía de Dockerfiles](https://docs.railway.com/builds/dockerfiles).
2. En la pestaña **Variables** del servicio de la API, crea estas tres variables. El ejemplo supone que el servicio MySQL se llama `rutas_db` y que ejecutaste el SQL anterior:

   ~~~text
   DB_URL=jdbc:mysql://${{rutas_db.MYSQLHOST}}:${{rutas_db.MYSQLPORT}}/rutas_db?serverTimezone=UTC&allowPublicKeyRetrieval=true
   DB_USER=${{rutas_db.MYSQLUSER}}
   DB_PASSWORD=${{rutas_db.MYSQLPASSWORD}}
   ~~~

   Railway resolverá las referencias con las variables del servicio MySQL. Si le pusiste otro nombre, sustituye `rutas_db` **dentro de las referencias** por el nombre de tu servicio. El `/rutas_db` de la URL es el esquema que creó el SQL. La API usa la red privada para conectar con MySQL; no necesita el TCP Proxy. [Guía de variables de Railway](https://docs.railway.com/variables).

3. Revisa **Staged/Pending changes** antes de pulsar **Deploy**: deben aparecer el servicio y las variables previstos, sin eliminación de la API ni cambios de imagen de MySQL. Aplica los cambios y espera a que el despliegue indique **Success/Online**.
4. En el servicio de la API abre **Settings → Networking → Public Networking → Generate Domain**. Railway proporcionará una URL `https://...up.railway.app`. La aplicación escucha en `PORT`, que Railway proporciona; en local usa `8081` si no configuras otro puerto.
5. Revisa los logs. Spring Boot debe arrancar y el pool de conexiones de MySQL debe iniciarse sin errores.

## 3. Comprobar la API pública

Sustituye `https://TU-DOMINIO.up.railway.app` por el dominio generado para tu servicio:

- `GET https://TU-DOMINIO.up.railway.app/rutas` debe devolver un array JSON con las rutas de ejemplo.
- `https://TU-DOMINIO.up.railway.app/swagger-ui.html` abre Swagger UI.
- `https://TU-DOMINIO.up.railway.app/v3/api-docs` devuelve la definición OpenAPI en JSON.

Desde Swagger UI o Postman, prueba las cinco operaciones. Usa el ID devuelto al crear la ruta para las tres últimas llamadas:

| Operación | Método y ruta | Resultado esperado |
| --- | --- | --- |
| Listar | `GET /rutas` | `200` y lista JSON |
| Consultar | `GET /rutas/{id}` | `200` y una ruta |
| Crear | `POST /rutas` | `201` y ruta con ID nuevo |
| Modificar | `PUT /rutas/{id}` | `200` y ruta actualizada |
| Borrar | `DELETE /rutas/{id}` | `204` |

JSON de ejemplo para `POST` y `PUT` (envía `Content-Type: application/json`):

~~~json
{
  "nombre": "Ruta de prueba",
  "comunidad": "Madrid",
  "provincia": "Madrid",
  "dificultad": "FACIL",
  "distanciaKm": 5.2,
  "desnivelPositivoM": 150,
  "duracionHoras": 2,
  "descripcion": "Registro de prueba"
}
~~~

Para comprobar el borrado, consulta de nuevo el ID eliminado: la API debe devolver `404`. El filtro opcional `GET /rutas?dificultad=FACIL` también está disponible.

## 4. Probar el contenedor en local

1. Prepara MySQL local con `sql/rutas_db.sql`.
2. Crea en la raíz del proyecto un archivo **`.env.local`** con tus propios valores. `.gitignore` excluye este archivo:

   ~~~text
   DB_URL=jdbc:mysql://host.docker.internal:3306/rutas_db?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false
   DB_USER=tu_usuario_mysql
   DB_PASSWORD=tu_contraseña_mysql
   PORT=8081
   ~~~

3. En PowerShell, desde la raíz del proyecto, ejecuta:

   ~~~powershell
   docker build -t rutas-montana-api .
   docker run --rm --name rutas-api -p 8081:8081 --env-file .env.local rutas-montana-api
   ~~~

4. Abre `http://localhost:8081/rutas`. Si devuelve las rutas, el contenedor ha arrancado y se ha conectado a MySQL. Deténlo con `Ctrl+C`.

`host.docker.internal` permite que el contenedor de Docker Desktop alcance el MySQL instalado en Windows. El `Dockerfile` compila con Java 17 dentro de Docker, aunque el Java predeterminado de Windows sea otro.

## Problemas habituales

| Síntoma | Qué revisar |
| --- | --- |
| `Table 'rutas_db.rutas' doesn't exist` | Ejecuta el SQL y comprueba que `DB_URL` termina en `/rutas_db`. |
| `Access denied` | Revisa `DB_USER` y `DB_PASSWORD`, preferiblemente como referencias al servicio MySQL. |
| `Communications link failure` | Comprueba que MySQL está activo y que `DB_URL` usa `MYSQLHOST` privado dentro de Railway o `host.docker.internal` desde Docker local. |
| La URL pública no responde | Comprueba el estado del servicio, sus logs y que el dominio apunta al puerto en que escucha `PORT`. |

No subas contraseñas ni archivos `.env` a GitHub. El frontend independiente se conecta a esta API por HTTPS; si lo publicas en otro dominio, añade ese origen a la configuración CORS del backend antes de usarlo desde el navegador.
