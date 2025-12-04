# Configuración de MySQL para ProyectoZYNC

## Requisitos Previos

1. **MySQL Server 8.0+** instalado y ejecutándose
2. **MySQL Workbench** (opcional, para administración visual)

## Configuración Rápida

### 1. Instalar MySQL (si no está instalado)

**Windows:**
- Descargar MySQL Installer desde: https://dev.mysql.com/downloads/installer/
- Ejecutar el instalador y seleccionar "MySQL Server" y "MySQL Workbench"
- Durante la instalación, configurar:
  - Puerto: `3306` (por defecto)
  - Usuario root: `root`
  - Contraseña: dejar vacía o usar `root`

**Verificar instalación:**
```bash
mysql --version
```

### 2. Crear la Base de Datos

**Opción A: Automática (Recomendada)**
La aplicación creará automáticamente la base de datos `RedSocialZync` al iniciar.

**Opción B: Manual**
```sql
-- Conectar a MySQL
mysql -u root -p

-- Crear base de datos
CREATE DATABASE RedSocialZync CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Verificar
SHOW DATABASES;
```

### 3. Configuración de la Aplicación

El archivo `application.properties` ya está configurado:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/RedSocialZync?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

### 4. Ejecutar la Aplicación

```bash
# Desde el directorio del proyecto
mvn spring-boot:run

# O usando el IDE
# Ejecutar ProyectoZyncApplication.java
```

## Estructura de Base de Datos Generada

### Tablas Principales

1. **usuarios**
   - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
   - `username` (VARCHAR(50), UNIQUE, NOT NULL)
   - `email` (VARCHAR(100), UNIQUE, NOT NULL)
   - `password` (VARCHAR(255), NOT NULL)
   - `bio` (TEXT)
   - `avatar_url` (VARCHAR(255))
   - `juego_favorito` (VARCHAR(100))
   - `twitch_channel` (VARCHAR(50))
   - `followers_count` (INT, DEFAULT 0)
   - `following_count` (INT, DEFAULT 0)
   - `posts_count` (INT, DEFAULT 0)
   - `is_active` (BOOLEAN, DEFAULT true)
   - `created_at` (TIMESTAMP)
   - `updated_at` (TIMESTAMP)

2. **publicaciones**
   - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
   - `texto` (TEXT, NOT NULL)
   - `imagen_url` (VARCHAR(500))
   - `likes_count` (INT, DEFAULT 0)
   - `juego_relacionado` (VARCHAR(100))
   - `is_active` (BOOLEAN, DEFAULT true)
   - `created_at` (TIMESTAMP)
   - `updated_at` (TIMESTAMP)
   - `usuario_id` (BIGINT, FOREIGN KEY)

3. **comentarios**
   - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
   - `contenido` (TEXT, NOT NULL)
   - `is_active` (BOOLEAN, DEFAULT true)
   - `created_at` (TIMESTAMP)
   - `updated_at` (TIMESTAMP)
   - `usuario_id` (BIGINT, FOREIGN KEY)
   - `publicacion_id` (BIGINT, FOREIGN KEY)

4. **likes**
   - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
   - `created_at` (TIMESTAMP)
   - `usuario_id` (BIGINT, FOREIGN KEY)
   - `publicacion_id` (BIGINT, FOREIGN KEY)
   - UNIQUE KEY `unique_user_post_like` (`usuario_id`, `publicacion_id`)

5. **user_settings**
   - `id` (BIGINT, AUTO_INCREMENT, PRIMARY KEY)
   - `usuario_id` (BIGINT, FOREIGN KEY)
   - `dark_mode` (BOOLEAN, DEFAULT true)
   - `notifications` (BOOLEAN, DEFAULT true)
   - `public_profile` (BOOLEAN, DEFAULT true)
   - `sounds` (BOOLEAN, DEFAULT true)
   - `language` (VARCHAR(5), DEFAULT 'es')
   - `email_notifications` (BOOLEAN, DEFAULT true)
   - `auto_play_videos` (BOOLEAN, DEFAULT false)

## Datos de Ejemplo

Al iniciar la aplicación, se crearán automáticamente:

- **Usuarios de ejemplo:**
  - `gamer1` / `gamer1@example.com` / `password123`
  - `gamer2` / `gamer2@example.com` / `password123`

- **Publicaciones de ejemplo** con contenido gaming

## API Endpoints Disponibles

### Usuarios
- `GET /api/usuarios` - Listar usuarios (paginado)
- `POST /api/usuarios` - Crear usuario
- `GET /api/usuarios/{id}` - Obtener usuario por ID
- `PUT /api/usuarios/{id}` - Actualizar usuario
- `DELETE /api/usuarios/{id}` - Eliminar usuario
- `POST /api/usuarios/auth` - Autenticar usuario
- `GET /api/usuarios/search?q=term` - Buscar usuarios

### Páginas Web
- `http://localhost:8080/` - Página principal
- `http://localhost:8080/configuracion` - Configuración de usuario
- `http://localhost:8080/perfil` - Perfil de usuario

## Solución de Problemas

### Error de Conexión
```
Communications link failure
```
**Solución:**
1. Verificar que MySQL esté ejecutándose
2. Verificar puerto 3306
3. Verificar usuario/contraseña en `application.properties`

### Error de Zona Horaria
```
The server time zone value 'XXX' is unrecognized
```
**Solución:** Ya incluido `serverTimezone=UTC` en la URL de conexión.

### Error de Autenticación
```
Access denied for user 'root'@'localhost'
```
**Solución:**
1. Verificar contraseña en `application.properties`
2. O cambiar a usuario con permisos adecuados

## Comandos Útiles de MySQL

```sql
-- Ver todas las bases de datos
SHOW DATABASES;

-- Usar la base de datos
USE RedSocialZync;

-- Ver todas las tablas
SHOW TABLES;

-- Ver estructura de una tabla
DESCRIBE usuarios;

-- Ver datos de ejemplo
SELECT * FROM usuarios;
SELECT * FROM publicaciones;

-- Limpiar datos (cuidado!)
DELETE FROM comentarios;
DELETE FROM likes;
DELETE FROM publicaciones;
DELETE FROM user_settings;
DELETE FROM usuarios;
```

## Monitoreo

Para ver las consultas SQL en tiempo real, revisar los logs de la aplicación. Las consultas se muestran gracias a:

```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```
