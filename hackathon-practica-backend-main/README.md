# Backend de Taskly

API Java con Spring Boot, Maven y SQL Server. El paquete base sigue la estructura indicada:
`hct.gomez.pinto.massiel`.

## Requisitos

- JDK 21 o superior
- Maven 3.9+
- SQL Server accesible desde el equipo
- Haber ejecutado `PracticaHackathon.sql` para crear `dbo.Tasks`

## Configuración

Configura las variables de entorno antes de iniciar la aplicación. En PowerShell:

```powershell
$env:DB_USERNAME = "tu_usuario_sql"
$env:DB_PASSWORD = "tu_contraseña_sql"
# Opcional si SQL Server no está en localhost:1433:
$env:DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=PracticaHackathon;encrypt=true;trustServerCertificate=true"
```

## Ejecutar

Desde esta carpeta:

```powershell
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`, como espera el proxy del frontend.

## Endpoints

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/tasks?active=true` | Lista tareas activas; usa `active=false` para archivadas |
| POST | `/api/tasks` | Crea una tarea |
| PUT | `/api/tasks/{id}` | Edita título y descripción |
| PATCH | `/api/tasks/{id}/deactivate` | Archiva una tarea |
| PATCH | `/api/tasks/{id}/restore` | Restaura una tarea |
| GET | `/api/tasks/export/pdf` | Descarga el reporte PDF |

El cuerpo de creación y edición es JSON: `{"title":"Mi tarea","description":"Detalles"}`.
