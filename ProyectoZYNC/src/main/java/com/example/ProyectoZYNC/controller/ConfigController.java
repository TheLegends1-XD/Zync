package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.model.UserSettings;
import com.example.ProyectoZYNC.service.UserSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class ConfigController {

    @Autowired
    private UserSettingsService userSettingsService;

    @GetMapping("/configuracion")
    public String mostrarConfiguracion(Model model, HttpSession session) {
        model.addAttribute("titulo", "Configuración - Zync");
        
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) {
            return "redirect:/home?error=not_logged_in";
        }
        
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("usuario", usuarioDTO);

        try {
            UserSettings settings = userSettingsService.getUserSettings(usuarioDTO.getId());
            model.addAttribute("settings", settings);
        } catch (Exception e) {
            model.addAttribute("settings", new UserSettings()); // Usar valores por defecto
        }
        
        return "configuracion";
    }

    @PostMapping("/guardar-configuracion")
    public String guardarConfiguracion(
            @RequestParam(value = "darkMode", defaultValue = "false") boolean darkMode,
            @RequestParam(value = "notifications", defaultValue = "false") boolean notifications,
            @RequestParam(value = "publicProfile", defaultValue = "false") boolean publicProfile,
            @RequestParam(value = "sounds", defaultValue = "false") boolean sounds,
            @RequestParam(value = "language", defaultValue = "es") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) {
            return "redirect:/home?error=not_logged_in";
        }
        
        try {
            Long userId = usuarioDTO.getId();
            userSettingsService.updateUserSettings(userId, darkMode, notifications, 
                                                 publicProfile, sounds, language);
            
            redirectAttributes.addFlashAttribute("mensaje", "Configuración guardada correctamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al guardar la configuración: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/configuracion";
    }

    @PostMapping("/restablecer-configuracion")
    public String restablecerConfiguracion(HttpSession session, RedirectAttributes redirectAttributes) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) {
            return "redirect:/home?error=not_logged_in";
        }

        try {
            Long userId = usuarioDTO.getId();
            userSettingsService.resetToDefaults(userId);
            
            redirectAttributes.addFlashAttribute("mensaje", "Configuración restablecida a valores por defecto");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al restablecer la configuración: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/configuracion";
    }
}
