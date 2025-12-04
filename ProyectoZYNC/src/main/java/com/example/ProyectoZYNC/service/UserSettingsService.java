package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.UserSettings;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.repository.UserSettingsRepository;
import com.example.ProyectoZYNC.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserSettingsService {
    
    @Autowired
    private UserSettingsRepository userSettingsRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    /**
     * Obtener configuraciones de un usuario
     * Si no existen, crear configuraciones por defecto
     */
    public UserSettings getUserSettings(Long userId) {
        // Buscar por usuario
        Usuario usuario = usuarioRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));
        
        Optional<UserSettings> settings = userSettingsRepository.findByUsuario(usuario);
        
        if (settings.isPresent()) {
            return settings.get();
        } else {
            // Crear configuraciones por defecto
            UserSettings defaultSettings = new UserSettings(usuario);
            return userSettingsRepository.save(defaultSettings);
        }
    }
    
    /**
     * Guardar configuraciones de usuario
     */
    public UserSettings saveUserSettings(UserSettings settings) {
        return userSettingsRepository.save(settings);
    }
    
    /**
     * Actualizar configuraciones específicas
     */
    public UserSettings updateUserSettings(Long userId, Boolean darkMode, Boolean notifications, 
                                         Boolean publicProfile, Boolean sounds, String language) {
        UserSettings settings = getUserSettings(userId);
        
        if (darkMode != null) settings.setDarkMode(darkMode);
        if (notifications != null) settings.setNotifications(notifications);
        if (publicProfile != null) settings.setPublicProfile(publicProfile);
        if (sounds != null) settings.setSounds(sounds);
        if (language != null && !language.trim().isEmpty()) settings.setLanguage(language);
        
        return userSettingsRepository.save(settings);
    }
    
    /**
     * Restablecer configuraciones a valores por defecto
     */
    public UserSettings resetToDefaults(Long userId) {
        UserSettings settings = getUserSettings(userId);
        
        settings.setDarkMode(true);
        settings.setNotifications(true);
        settings.setPublicProfile(true);
        settings.setSounds(true);
        settings.setLanguage("es");
        settings.setEmailNotifications(true);
        settings.setAutoPlayVideos(false);
        
        return userSettingsRepository.save(settings);
    }
    
    /**
     * Eliminar configuraciones de usuario
     */
    public void deleteUserSettings(Long userId) {
        Usuario usuario = usuarioRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));
        userSettingsRepository.deleteByUsuario(usuario);
    }
    
    /**
     * Verificar si un usuario tiene configuraciones
     */
    public boolean hasUserSettings(Long userId) {
        Usuario usuario = usuarioRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));
        return userSettingsRepository.existsByUsuario(usuario);
    }
    
    /**
     * Obtener configuraciones por ID
     */
    public Optional<UserSettings> getSettingsById(Long id) {
        return userSettingsRepository.findById(id);
    }
    
    /**
     * Alternar modo oscuro
     */
    public UserSettings toggleDarkMode(Long userId) {
        UserSettings settings = getUserSettings(userId);
        settings.setDarkMode(!settings.getDarkMode());
        return userSettingsRepository.save(settings);
    }
    
    /**
     * Alternar notificaciones
     */
    public UserSettings toggleNotifications(Long userId) {
        UserSettings settings = getUserSettings(userId);
        settings.setNotifications(!settings.getNotifications());
        return userSettingsRepository.save(settings);
    }
    
    /**
     * Cambiar idioma
     */
    public UserSettings changeLanguage(Long userId, String language) {
        UserSettings settings = getUserSettings(userId);
        settings.setLanguage(language);
        return userSettingsRepository.save(settings);
    }
}
