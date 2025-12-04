package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ComunidadesController {

    @GetMapping("/comunidades")
    public String comunidades(Model model, HttpSession session) {
        model.addAttribute("titulo", "Comunidades de Gamers");
        
        // Verificar autenticación
        UsuarioDTO usuarioActual = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioActual != null) {
            model.addAttribute("usuario", usuarioActual);
            model.addAttribute("isLoggedIn", true);
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        // Crear lista de comunidades
        List<ComunidadInfo> comunidades = new ArrayList<>();
        comunidades.add(new ComunidadInfo("League of Legends España", 
                "Comunidad oficial de LoL en español", "45.2K miembros", 
                "/img/lolicono.svg.png", true));
        
        comunidades.add(new ComunidadInfo("Valorant Competitivo", 
                "Para jugadores competitivos de Valorant", "23.8K miembros", 
                "/img/valorantlogo.png", true));
        
        comunidades.add(new ComunidadInfo("Minecraft Builders", 
                "Constructores y creativos de Minecraft", "67.1K miembros", 
                "/img/minecrafticono.png", false));
        
        comunidades.add(new ComunidadInfo("Fortnite Battle Royale", 
                "Todo sobre Fortnite BR y competitivo", "89.5K miembros", 
                "/img/fornite.png", true));
        
        comunidades.add(new ComunidadInfo("CS:GO 2 Tactics", 
                "Estrategias y tácticas para CS:GO 2", "34.7K miembros", 
                "/img/counterlogo.png", false));
        
        comunidades.add(new ComunidadInfo("Streamers Unidos", 
                "Comunidad para streamers y creadores", "12.3K miembros", 
                "/img/auronlogo.png", true));
        
        model.addAttribute("comunidades", comunidades);
        return "comunidades";
    }

    // Clase interna para información de comunidades
    public static class ComunidadInfo {
        private String nombre;
        private String descripcion;
        private String miembros;
        private String imagen;
        private boolean activa;

        public ComunidadInfo(String nombre, String descripcion, String miembros, 
                           String imagen, boolean activa) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.miembros = miembros;
            this.imagen = imagen;
            this.activa = activa;
        }

        // Getters
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }
        public String getMiembros() { return miembros; }
        public String getImagen() { return imagen; }
        public boolean isActiva() { return activa; }
    }
}