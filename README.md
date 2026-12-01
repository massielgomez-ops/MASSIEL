# MASSIEL

Aplicación Taskly con frontend Angular, API REST en Java/Spring Boot y SQL Server.

## Estructura

- `hackathon-practica-frontend-main/`: aplicación Angular.
- `hackathon-practica-backend-main/`: API Spring Boot, organizada bajo el paquete `hct.gomez.pinto.massiel`.
- `PracticaHackathon.sql`: creación idempotente del esquema y datos de ejemplo, incluida la tabla `Tasks`.

## Preparar la base de datos

Ejecuta `PracticaHackathon.sql` en SQL Server Management Studio o con `sqlcmd`. El script crea la base `PracticaHackathon`, conserva las tablas de clientes, ubigeo, pedidos y envíos, y agrega la tabla usada por Taskly.

## Iniciar el backend

Requiere JDK 21 o superior, Maven 3.9+ y SQL Server. Configura las credenciales de SQL Server en variables de entorno; no guardes contraseñas en archivos versionados.

```powershell
$env:DB_USERNAME = "tu_usuario_sql"
$env:DB_PASSWORD = "tu_contraseña_sql"
Set-Location .\hackathon-practica-backend-main
mvn spring-boot:run
```

La API escucha en `http://localhost:8080`. Para cambiar la conexión, configura la variable `DB_URL`; revisa el README del backend para más detalles y la lista de endpoints.

## Iniciar el frontend

Requiere Node.js y npm.

```powershell
Set-Location .\hackathon-practica-frontend-main
npm ci
npm start
```

El proxy de desarrollo envía `/api` al backend en `localhost:8080`.
