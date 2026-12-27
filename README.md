# Rutas de montaña API

API REST de rutas de montaña hecha con Spring Boot, MySQL y Swagger UI.

## Arranque local

Requiere Java 17, Maven y MySQL 8. Ejecuta `sql/rutas_db.sql` en MySQL para crear la tabla y los datos de ejemplo. Configura estas variables de entorno en IntelliJ o en la terminal:

| Variable | Descripción |
| --- | --- |
| `DB_URL` | URL JDBC, por ejemplo `jdbc:mysql://localhost:3306/rutas_db` |
| `DB_USER` | Usuario de MySQL |
| `DB_PASSWORD` | Contraseña de MySQL |
| `PORT` | Puerto HTTP; por defecto `8081` |

Ejecuta `com.tutorial.rutas.RutasApplication`. La API estará en `http://localhost:8081/rutas` y Swagger UI en `http://localhost:8081/swagger-ui.html` si usas el puerto por defecto.

No guardes credenciales ni archivos `.env` en el repositorio.
