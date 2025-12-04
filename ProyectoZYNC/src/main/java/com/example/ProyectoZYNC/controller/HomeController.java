package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.PublicacionDTO;
import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.model.Juego;
import com.example.ProyectoZYNC.model.Streamer;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.service.UsuarioService;
import com.example.ProyectoZYNC.service.PublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;

import java.util.*;

@Controller
public class HomeController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PublicacionService publicacionService;

    @Autowired
    private com.example.ProyectoZYNC.service.ClipService clipService;

    @Autowired
    private AuthenticationManager authenticationManager; // Inyectar AuthenticationManager

    private List<Juego> juegosTendencia;
    private List<Streamer> streamers;

    public HomeController() {
        inicializarDatosEstaticos();
    }

    private void inicializarDatosEstaticos() {
        juegosTendencia = new ArrayList<>();
        juegosTendencia.add(new Juego("League of Legends", "https://images.igdb.com/igdb/image/upload/t_cover_big/co49p6.jpg", "245K espectadores"));
        juegosTendencia.add(new Juego("Valorant", "https://images.igdb.com/igdb/image/upload/t_cover_big/co2mvt.jpg", "189K espectadores"));
        juegosTendencia.add(new Juego("Minecraft", "https://images.igdb.com/igdb/image/upload/t_cover_big/co49p5.jpg", "132K espectadores"));
        juegosTendencia.add(new Juego("CS:GO 2", "https://images.igdb.com/igdb/image/upload/t_cover_big/co6s0a.jpg", "98K espectadores"));
        juegosTendencia.add(new Juego("Apex Legends", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1nxb.jpg", "76K espectadores"));

        streamers = new ArrayList<>();
        streamers.add(new Streamer("Auronplay", "/img/auronlogo.png", "EN VIVO", "Just Chatting", "45K"));
        streamers.add(new Streamer("TheGrefg", "/img/greflogo.jpg", "EN VIVO", "Fortnite", "32K"));
        streamers.add(new Streamer("Ibai", "/img/ibailogo.png", "OFFLINE", "Variedad", "0"));
    }

    @GetMapping("/")
    public String redirectToHome() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Model model, HttpSession session) {
        model.addAttribute("titulo", "Zync - Red Social para Gamers");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isLoggedIn = auth != null && auth.isAuthenticated() && !(auth.getPrincipal() instanceof String);

        if (isLoggedIn) {
            String username = auth.getName();
            UsuarioDTO usuarioEnSesion = (UsuarioDTO) session.getAttribute("usuario");

            if (usuarioEnSesion == null || !username.equals(usuarioEnSesion.getUsername())) {
                usuarioService.obtenerUsuarioPorUsername(username).ifPresent(usuario -> {
                    UsuarioDTO usuarioDTO = UsuarioDTO.fromEntity(usuario);
                    session.setAttribute("usuario", usuarioDTO);
                    model.addAttribute("usuario", usuarioDTO);
                });
            } else {
                model.addAttribute("usuario", usuarioEnSesion);
            }
        }
        
        model.addAttribute("isLoggedIn", isLoggedIn);

        try {
            var publicacionesPage = publicacionService.obtenerPublicacionesActivas(
                org.springframework.data.domain.PageRequest.of(0, 10)
            );
            List<PublicacionDTO> publicacionesDTO = publicacionesPage.getContent().stream()
                .map(PublicacionDTO::fromEntity)
                .toList();
            model.addAttribute("publicaciones", publicacionesDTO);
        } catch (Exception e) {
            e.printStackTrace(); // Añadido para depuración
            model.addAttribute("publicaciones", new ArrayList<PublicacionDTO>());
        }

        try {
            var clipsFeed = clipService.obtenerClipsActivosTop50();
            if (clipsFeed == null || clipsFeed.isEmpty()) {
                clipsFeed = clipService.obtenerClipsLocalesTop50();
            }
            model.addAttribute("clipsFeed", clipsFeed);
        } catch (Exception e) {
            model.addAttribute("clipsFeed", clipService.obtenerClipsLocalesTop50());
        }

        model.addAttribute("juegosTendencia", juegosTendencia);
        model.addAttribute("streamers", streamers);

        return "home";
    }

    @PostMapping("/api/registro")
    @ResponseBody
    public ResponseEntity<?> registroApi(@Valid @RequestBody Usuario usuario, BindingResult bindingResult, HttpSession session) {
        Map<String, String> errors = new HashMap<>();

        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        }

        if (usuario.getUsername() != null && usuarioService.existeUsername(usuario.getUsername())) {
            errors.put("username", "Este nombre de usuario ya está en uso.");
        }
        if (usuario.getEmail() != null && usuarioService.existeEmail(usuario.getEmail())) {
            errors.put("email", "Este correo electrónico ya está registrado.");
        }

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Errores de validación", "errors", errors));
        }

        usuario.setBio("Nuevo usuario en Zync");
        usuario.setAvatar("/img/valorantlogo.png");

        try {
            // Guardar la contraseña en texto plano antes de que el servicio la encripte
            String rawPassword = usuario.getPassword();
            usuarioService.registrarUsuario(usuario);

            // Autenticar al usuario recién registrado
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(usuario.getUsername(), rawPassword);
            Authentication authentication = authenticationManager.authenticate(authToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Cargar el DTO del usuario en la sesión
            usuarioService.obtenerUsuarioPorUsername(usuario.getUsername()).ifPresent(registeredUser -> {
                UsuarioDTO usuarioDTO = UsuarioDTO.fromEntity(registeredUser);
                session.setAttribute("usuario", usuarioDTO);
            });

            return ResponseEntity.ok(Map.of("success", true, "message", "Registro exitoso", "redirect", "/home"));
        } catch (Exception e) { // Capturar cualquier excepción durante el registro o autenticación
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/nueva-publicacion")
    public String nuevaPublicacion(@RequestParam String texto, @RequestParam String juego,
                                  @RequestParam(required = false) String imagen, HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO != null) {
            try {
                Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
                if (usuarioOptional.isPresent()) {
                    Usuario usuario = usuarioOptional.get();
                    
                    Publicacion nuevaPublicacion = new Publicacion();
                    nuevaPublicacion.setTexto(texto);
                    nuevaPublicacion.setImagen(imagen);
                    nuevaPublicacion.setJuego(juego.equals("Seleccionar juego...") ? null : juego);
                    nuevaPublicacion.setUsuario(usuario);
                    
                    publicacionService.crearPublicacion(nuevaPublicacion);
                    
                    usuarioDTO.setPosts(usuario.getPosts());
                    session.setAttribute("usuario", usuarioDTO);
                }
            } catch (Exception e) {
                System.out.println("Error creando publicación: " + e.getMessage());
            }
        }
        return "redirect:/home";
    }
    
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/registro")
    public String showRegistrationPage() {
        return "registro";
    }
}
