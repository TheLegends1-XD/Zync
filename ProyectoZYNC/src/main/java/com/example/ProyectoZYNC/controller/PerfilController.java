package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.PublicacionDTO;
import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.service.UsuarioService;
import com.example.ProyectoZYNC.service.PublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
public class PerfilController {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private PublicacionService publicacionService;

    @Autowired
    private com.example.ProyectoZYNC.service.ClipService clipService;

    @GetMapping("/perfil")
    public String perfil(Model model, HttpSession session) {
        UsuarioDTO usuario = (UsuarioDTO) session.getAttribute("usuario");
        if (usuario == null) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !(auth.getPrincipal() instanceof String)) {
                String username = auth.getName();
                usuarioService.obtenerUsuarioPorUsername(username).ifPresent(u -> {
                    UsuarioDTO usuarioDTO = UsuarioDTO.fromEntity(u);
                    session.setAttribute("usuario", usuarioDTO);
                });
            }
            if (usuario == null) {
                return "redirect:/home";
            }
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("isLoggedIn", true);
        try {
            Optional<Usuario> usuarioEntity = usuarioService.obtenerUsuarioPorUsername(usuario.getUsername());
            if (usuarioEntity.isPresent()) {
                Usuario u = usuarioEntity.get();
                List<Publicacion> publicaciones = publicacionService.obtenerPublicacionesPorUsuario(u.getId());
                List<PublicacionDTO> publicacionesDTO = publicaciones.stream()
                        .map(PublicacionDTO::fromEntity)
                        .toList();
                model.addAttribute("publicacionesUsuario", publicacionesDTO);
                List<Usuario> todos = usuarioService.obtenerUsuariosActivos();
                List<UsuarioDTO> seguidos = todos.stream()
                        .filter(x -> !x.getUsername().equals(usuario.getUsername()))
                        .limit(5)
                        .map(UsuarioDTO::fromEntity)
                        .toList();
                model.addAttribute("usuariosSeguidos", seguidos);

                try {
                    var clips = clipService.obtenerClipsPorUsuario(u.getId());
                    model.addAttribute("clips", clips);
                } catch (Exception ex) {
                    model.addAttribute("clips", java.util.List.of());
                }
            } else {
                model.addAttribute("publicacionesUsuario", new ArrayList<PublicacionDTO>());
                model.addAttribute("usuariosSeguidos", new ArrayList<UsuarioDTO>());
                model.addAttribute("clips", java.util.List.of());
            }
        } catch (Exception e) {
            model.addAttribute("publicacionesUsuario", new ArrayList<PublicacionDTO>());
            model.addAttribute("usuariosSeguidos", new ArrayList<UsuarioDTO>());
            model.addAttribute("clips", java.util.List.of());
        }
        return "perfil";
    }

    @PostMapping("/editar-perfil")
    public String editarPerfil(@RequestParam String username, @RequestParam String bio,
                              @RequestParam String juegoFavorito, @RequestParam String twitch,
                              @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
                              HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO != null) {
            try {
                // Obtener el usuario real de la base de datos
                Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
                
                if (usuarioOptional.isPresent()) {
                    Usuario usuario = usuarioOptional.get();
                    
                    // Actualizar los datos del usuario
                    usuario.setUsername(username);
                    usuario.setBio(bio);
                    usuario.setJuegoFavorito(juegoFavorito);
                    usuario.setTwitch(twitch);
                    
                    // Manejar la subida de imagen de perfil
                    if (profileImage != null && !profileImage.isEmpty()) {
                        System.out.println("=== PROCESANDO IMAGEN DE PERFIL ===");
                        System.out.println("Archivo recibido: " + profileImage.getOriginalFilename());
                        System.out.println("Tamaño: " + profileImage.getSize() + " bytes");
                        System.out.println("Tipo: " + profileImage.getContentType());
                        
                        String avatarUrl = saveProfileImage(profileImage, usuario.getId());
                        if (avatarUrl != null) {
                            System.out.println("Avatar URL generada: " + avatarUrl);
                            System.out.println("Avatar anterior: " + usuario.getAvatar());
                            usuario.setAvatar(avatarUrl);
                            System.out.println("Avatar actualizado: " + usuario.getAvatar());
                        } else {
                            System.out.println("ERROR: No se pudo guardar la imagen");
                        }
                    } else {
                        System.out.println("No se recibió imagen de perfil o está vacía");
                    }
                    
                    // Guardar cambios en la base de datos
                    Usuario usuarioActualizado = usuarioService.actualizarUsuario(usuario);
                    
                    // Actualizar el DTO en la sesión
                    UsuarioDTO usuarioDTOActualizado = UsuarioDTO.fromEntity(usuarioActualizado);
                    session.setAttribute("usuario", usuarioDTOActualizado);
                }
            } catch (Exception e) {
                System.out.println("Error actualizando perfil: " + e.getMessage());
            }
        }
        return "redirect:/perfil?updated=true";
    }
    
    /**
     * Método para guardar la imagen de perfil subida
     */
    private String saveProfileImage(MultipartFile file, Long userId) {
        try {
            System.out.println("=== GUARDANDO IMAGEN DE PERFIL ===");
            System.out.println("Usuario ID: " + userId);
            
            // Validar el archivo
            if (file.isEmpty()) {
                System.out.println("ERROR: Archivo vacío");
                return null;
            }
            
            // Validar tipo de archivo
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                System.out.println("Tipo de archivo no válido: " + contentType);
                return null;
            }
            
            // Validar tamaño (5MB máximo)
            if (file.getSize() > 5 * 1024 * 1024) {
                System.out.println("Archivo demasiado grande: " + file.getSize() + " bytes");
                return null;
            }
            
            // Crear directorio si no existe (fuera del proyecto para que sea accesible)
            String uploadDir = System.getProperty("user.dir") + "/uploads/profiles/";
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
                System.out.println("Directorio creado: " + uploadDir);
            }
            
            // Generar nombre único para el archivo
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String uniqueFilename = "profile_" + userId + "_" + UUID.randomUUID().toString() + fileExtension;
            
            // Guardar el archivo
            Path filePath = Paths.get(uploadDir + uniqueFilename);
            Files.copy(file.getInputStream(), filePath);
            
            // Retornar la URL relativa para acceder a la imagen
            String imageUrl = "/uploads/profiles/" + uniqueFilename;
            System.out.println("Imagen guardada exitosamente: " + imageUrl);
            
            return imageUrl;
            
        } catch (IOException e) {
            System.out.println("Error guardando imagen de perfil: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
