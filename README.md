# El Buen Sabor — API

Backend REST para la gestión de pedidos, menú del día, catálogos, clientes, usuarios y dashboard de **El Buen Sabor**.

## Stack

- **Java 17** y **Spring Boot**
- **Spring Data JPA** + **MySQL 8**
- **Spring Security** + **JWT** (roles `ADMIN` y `CAJERA`)
- **Spring Web Services** (SOAP en `/ws`)
- **Maven Wrapper** incluido (`mvnw` / `mvnw.cmd`)

## Requisitos previos

- JDK 17
- MySQL 8.x en ejecución en `localhost:3306`
- Maven (o usar el wrapper incluido `./mvnw` / `mvnw.cmd`)

## 1. Base de datos

Crea la base de datos vacía. Hibernate generará/actualizará las tablas al iniciar:

```sql
CREATE DATABASE restaurante_db;
```

## 2. Configuración local

> **Importante:** no modifiques `application.properties`. Ese archivo se comparte en el repositorio y activa el perfil `local`. Tu configuración personal va únicamente en `application-local.properties`.

1. Copia la plantilla:

   ```text
   src/main/resources/application-local.properties.example
   ```

2. Renombra la copia como:

   ```text
   src/main/resources/application-local.properties
   ```

3. Completa estos valores:

   ```properties
   spring.datasource.username=TU_USUARIO_MYSQL
   spring.datasource.password=TU_PASSWORD_MYSQL

   # Clave Base64 de al menos 32 bytes (256 bits)
   JWT_SECRET=TU_CLAVE_BASE64

   # Token de Decolecta para consultar RUC en SUNAT
   DECOLECTA_TOKEN=TU_TOKEN_DECOLECTA
   ```

4. Genera `JWT_SECRET` con uno de estos comandos:

   ```bash
   # Node.js
   node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"

   # Git Bash / Linux / macOS
   openssl rand -base64 32
   ```

`application-local.properties` está en `.gitignore`, así que tus credenciales no se suben al repositorio.

## 3. Ejecutar el proyecto

Desde la carpeta del backend:

```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run

# Git Bash / Linux / macOS
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080/api`.

## 4. Acceso inicial

Al iniciar por primera vez, `DataInitializer` crea un usuario administrador si no existe. Sus credenciales están definidas en el código de inicialización; **cámbialas después del primer inicio** y no las publiques en documentación ni en el repositorio.

Roles disponibles:

- `ADMIN`: usuarios, dashboard, configuración del menú, anulaciones y escrituras de catálogo.
- `CAJERA`: pedidos, consultas de catálogo y clientes.

## 5. Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/auth/login` | Inicio de sesión y emisión del JWT |
| `GET` | `/api/menu/hoy` | Menú del día |
| `GET` | `/api/menu-dia` | Configuración del menú del día |
| `POST` | `/api/menu-dia/configurar` | Publicar/actualizar el menú del día (ADMIN) |
| `POST` | `/api/pedidos` | Crear pedido |
| `GET` | `/api/pedidos/hoy` | Pedidos del día |
| `GET` | `/api/pedidos/{id}` | Consultar un pedido |
| `PATCH` | `/api/pedidos/{id}/estado` | Cambiar estado (no permite `ANULADO`) |
| `PATCH` | `/api/pedidos/{id}/anular` | Anular pedido y reponer stock (ADMIN) |
| `GET` | `/api/consultas/ruc/{ruc}` | Consulta de RUC en SUNAT |
| `GET` | `/api/dashboard/resumen` | Resumen del día (ADMIN) |

## 6. Pruebas

```bash
./mvnw test
```

## 7. Seguridad

- No subas `application-local.properties` ni archivos `.env`.
- Usa una clave JWT distinta por entorno y rótala si se filtró.
- La aplicación valida al arrancar que `app.jwt.secret` sea Base64 y tenga al menos 32 bytes.
