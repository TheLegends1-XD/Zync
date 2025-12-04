-- Script de inicialización para la base de datos RedSocialZync
-- Este script se ejecuta automáticamente si la base de datos no existe
-- Usar la base de datos
USE RedSocialZync;

-- Las tablas se crearán automáticamente por Hibernate con spring.jpa.hibernate.ddl-auto=update

-- Insertar datos de ejemplo (opcional)
-- Estos datos se crearán automáticamente por el DataInitializer

-- Verificar que las tablas se crearon correctamente
-- SHOW TABLES;

-- Comentarios sobre la estructura:
-- 1. usuarios: Tabla principal de usuarios con validaciones
-- 2. publicaciones: Posts de usuarios con relación ManyToOne
-- 3. comentarios: Comentarios en publicaciones con relaciones ManyToOne
-- 4. likes: Sistema de likes con constraint único por usuario/publicación
-- 5. user_settings: Configuraciones de usuario con relación OneToOne
