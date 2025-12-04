package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
public class StreamsController {

    @GetMapping("/streams")
    public String streams(Model model, HttpSession session) {
        model.addAttribute("titulo", "Streams en Directo");
        
        // Verificar autenticación
        UsuarioDTO usuarioActual = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioActual != null) {
            model.addAttribute("usuario", usuarioActual);
            model.addAttribute("isLoggedIn", true);
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        // Crear lista de streams con más información
        List<StreamInfo> streams = new ArrayList<>();
        streams.add(new StreamInfo("Auronplay", "/img/auronlogo.png", "Fortnite", 
                "¡Nuevo evento en Fortnite! No te lo pierdas.", "3.2K espectadores",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQO-kvqc2eRpcU9oWnVMucD2WjnTOq58ZXgUQ&s"));
        
        streams.add(new StreamInfo("TheGrefg", "/img/greflogo.jpg", "League of Legends",
                "Climbeando en ranked, ¡vamos a por el challenger!", "5.7K espectadores",
                "https://phantom-marca.unidadeditorial.es/cc545c2b04a9eb71c0e2a48906c9f09d/crop/0x0/1278x719/resize/1200/f/jpg/assets/multimedia/imagenes/2020/12/06/16072886507118.jpg"));
        
        streams.add(new StreamInfo("Ibai", "/img/ibailogo.png", "Variedad",
                "Stream nocturno relajado, charlando con el chat", "12.4K espectadores",
                "https://phantom-marca.unidadeditorial.es/78fa9356adbd8e13bbd70f34e6d3d4bd/crop/0x0/1278x719/resize/828/f/jpg/assets/multimedia/imagenes/2022/06/12/16550521944813.jpg"));
        
        model.addAttribute("streams", streams);
        return "streams";
    }

    // Clase interna para información de streams
    public static class StreamInfo {
        private String streamer;
        private String avatar;
        private String juego;
        private String descripcion;
        private String espectadores;
        private String thumbnail;

        public StreamInfo(String streamer, String avatar, String juego, String descripcion, 
                         String espectadores, String thumbnail) {
            this.streamer = streamer;
            this.avatar = avatar;
            this.juego = juego;
            this.descripcion = descripcion;
            this.espectadores = espectadores;
            this.thumbnail = thumbnail;
        }

        // Getters
        public String getStreamer() { return streamer; }
        public String getAvatar() { return avatar; }
        public String getJuego() { return juego; }
        public String getDescripcion() { return descripcion; }
        public String getEspectadores() { return espectadores; }
        public String getThumbnail() { return thumbnail; }
    }
}