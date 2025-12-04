package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.UserSettings;
import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
    
    /**
     * Buscar configuraciones por Usuario
     */
    Optional<UserSettings> findByUsuario(Usuario usuario);
    
    /**
     * Verificar si existen configuraciones para un usuario
     */
    boolean existsByUsuario(Usuario usuario);
    
    /**
     * Eliminar configuraciones por Usuario
     */
    void deleteByUsuario(Usuario usuario);
    
    /**
     * Buscar usuarios con modo oscuro activado
     */
    @Query("SELECT us FROM UserSettings us WHERE us.darkMode = true")
    java.util.List<UserSettings> findUsersWithDarkMode();
    
    /**
     * Buscar usuarios con notificaciones activadas
     */
    @Query("SELECT us FROM UserSettings us WHERE us.notifications = true")
    java.util.List<UserSettings> findUsersWithNotificationsEnabled();
    
    /**
     * Contar usuarios por idioma
     */
    @Query("SELECT COUNT(us) FROM UserSettings us WHERE us.language = :language")
    Long countByLanguage(@Param("language") String language);
}
