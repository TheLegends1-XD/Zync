package com.example.ProyectoZYNC.config;

import com.example.ProyectoZYNC.model.*;
import com.example.ProyectoZYNC.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private PublicacionService publicacionService;
    
    @Autowired
    private UserSettingsService userSettingsService;
    
    @Override
    public void run(String... args) throws Exception {
        crearOActualizarUsuarioAdmin();
        crearUsuarios();
        crearPublicaciones();
        crearConfiguraciones();
    }
    
    private void crearUsuarios() {
        if (usuarioService.obtenerTodosLosUsuarios().stream().filter(u -> !u.getRole().equals(Role.ADMIN)).count() == 0) {
            Usuario gamer1 = new Usuario();
            gamer1.setUsername("gamer1");
            gamer1.setEmail("gamer1@example.com");
            gamer1.setPassword("password123");
            usuarioService.registrarUsuario(gamer1);

            Usuario gamer2 = new Usuario();
            gamer2.setUsername("gamer2");
            gamer2.setEmail("gamer2@example.com");
            gamer2.setPassword("password123");
            usuarioService.registrarUsuario(gamer2);
        }
    }
    
    private void crearPublicaciones() {
        if (publicacionService.contarPublicacionesActivas() == 0) {
            usuarioService.obtenerUsuarioPorUsername("gamer1").ifPresent(usuario -> {
                Publicacion pub1 = new Publicacion();
                pub1.setTexto("¡Mi primera publicación!");
                pub1.setUsuario(usuario);
                publicacionService.crearPublicacion(pub1);
            });
        }
    }
    
    private void crearConfiguraciones() {
        usuarioService.obtenerTodosLosUsuarios().forEach(usuario -> {
            if (!userSettingsService.hasUserSettings(usuario.getId())) {
                UserSettings settings = new UserSettings(usuario);
                userSettingsService.saveUserSettings(settings);
            }
        });
    }
    
    private void crearOActualizarUsuarioAdmin() {
        Optional<Usuario> adminOpt = usuarioService.obtenerUsuarioPorUsername("ADMIN");

        if (adminOpt.isEmpty()) {
            Usuario admin = new Usuario();
            admin.setUsername("ADMIN");
            admin.setEmail("admin@zync.com");
            admin.setPassword("ADMIN123");
            admin.setRole(Role.ADMIN);
            usuarioService.registrarUsuario(admin);
        } else {
            Usuario admin = adminOpt.get();
            admin.setPassword("ADMIN123");
            usuarioService.actualizarAdmin(admin);
        }
    }
}
