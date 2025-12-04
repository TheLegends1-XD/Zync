package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.ProyectoZYNC.model.Juego;
import com.example.ProyectoZYNC.service.JuegoService;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
public class JuegoController {

    private final JuegoService juegoService;

    public JuegoController(JuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @GetMapping("/juegos")
    public String listarJuegos(Model model, HttpSession session) {
        List<Juego> juegos = juegoService.obtenerJuegos();
        model.addAttribute("juegos", juegos);
        
        // Verificar autenticación
        UsuarioDTO usuarioActual = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioActual != null) {
            model.addAttribute("usuario", usuarioActual);
            model.addAttribute("isLoggedIn", true);
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        return "juegos";
    }
}
