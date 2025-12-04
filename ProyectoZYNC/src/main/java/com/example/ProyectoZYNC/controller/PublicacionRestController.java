package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.dto.ComentarioDTO;
import com.example.ProyectoZYNC.model.Comentario;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.service.PublicacionService;
import com.example.ProyectoZYNC.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/publicaciones")
@Validated
public class PublicacionRestController {

    @Autowired
    private PublicacionService publicacionService;
    
    @Autowired
    private UsuarioService usuarioService;

    /**
     * Dar like a una publicación
     * POST /api/publicaciones/{id}/like
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<?> darLike(@PathVariable @Positive(message = "El ID de la publicación debe ser positivo") Long id, HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        
        if (usuarioDTO == null) {
            return ResponseEntity.status(401).body(Map.of(
                "success", false,
                "message", "Debes iniciar sesión para dar like"
            ));
        }

        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Publicacion> publicacionOptional = publicacionService.obtenerPublicacionPorId(id);
            
            if (usuarioOptional.isEmpty() || publicacionOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Usuario o publicación no encontrados"
                ));
            }

            Usuario usuario = usuarioOptional.get();
            Publicacion publicacion = publicacionOptional.get();
            
            // Verificar si ya dio like
            boolean yaLeDioLike = publicacionService.usuarioYaDioLike(usuario.getId(), publicacion.getId());
            
            if (yaLeDioLike) {
                // Quitar like
                publicacionService.quitarLike(publicacion.getId(), usuario.getId());
                Long totalLikes = publicacionService.contarLikes(publicacion.getId());
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Like removido",
                    "liked", false,
                    "totalLikes", totalLikes
                ));
            } else {
                // Dar like
                publicacionService.darLike(publicacion.getId(), usuario.getId());
                
                Long totalLikes = publicacionService.contarLikes(publicacion.getId());
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Like agregado",
                    "liked", true,
                    "totalLikes", totalLikes
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al procesar like: " + e.getMessage()
            ));
        }
    }

    /**
     * Agregar comentario a una publicación
     * POST /api/publicaciones/{id}/comentarios
     */
    @PostMapping("/{id}/comentarios")
    public ResponseEntity<?> agregarComentario(@PathVariable @Positive(message = "El ID de la publicación debe ser positivo") Long id, 
                                             @Valid @RequestBody ComentarioDTO comentarioDTO,
                                             BindingResult result,
                                             HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        
        if (usuarioDTO == null) {
            return ResponseEntity.status(401).body(Map.of(
                "success", false,
                "message", "Debes iniciar sesión para comentar"
            ));
        }

        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            result.getFieldErrors().forEach(error -> 
                errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Errores de validación",
                "errors", errors
            ));
        }

        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Publicacion> publicacionOptional = publicacionService.obtenerPublicacionPorId(id);
            
            if (usuarioOptional.isEmpty() || publicacionOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Usuario o publicación no encontrados"
                ));
            }

            Usuario usuario = usuarioOptional.get();
            Publicacion publicacion = publicacionOptional.get();
            
            // Crear comentario
            Comentario comentario = new Comentario();
            comentario.setContenido(comentarioDTO.getTexto().trim());
            comentario.setUsuario(usuario);
            comentario.setPublicacion(publicacion);
            
            Comentario comentarioGuardado = publicacionService.agregarComentario(comentario);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Comentario agregado",
                "comentario", Map.of(
                    "id", comentarioGuardado.getId(),
                    "texto", comentarioGuardado.getContenido(),
                    "usuario", comentarioGuardado.getUsuario().getUsername(),
                    "avatar", comentarioGuardado.getUsuario().getAvatar(),
                    "fechaCreacion", comentarioGuardado.getCreatedAt()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al agregar comentario: " + e.getMessage()
            ));
        }
    }

    /**
     * Obtener comentarios de una publicación
     * GET /api/publicaciones/{id}/comentarios
     */
    @GetMapping("/{id}/comentarios")
    public ResponseEntity<?> obtenerComentarios(@PathVariable @Positive(message = "El ID de la publicación debe ser positivo") Long id) {
        try {
            Optional<Publicacion> publicacionOptional = publicacionService.obtenerPublicacionPorId(id);
            if (publicacionOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Publicación no encontrada"
                ));
            }

            java.util.List<Comentario> comentarios = publicacionService.obtenerComentarios(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "comentarios", comentarios.stream()
                    .map(comentario -> Map.of(
                        "id", comentario.getId(),
                        "texto", comentario.getContenido(),
                        "usuario", comentario.getUsuario().getUsername(),
                        "avatar", comentario.getUsuario().getAvatar(),
                        "fechaCreacion", comentario.getCreatedAt()
                    ))
                    .toList()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al obtener comentarios: " + e.getMessage()
            ));
        }
    }

    /**
     * Eliminar una publicación
     * DELETE /api/publicaciones/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPublicacion(@PathVariable @Positive(message = "El ID de la publicación debe ser positivo") Long id, 
                                               HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        
        if (usuarioDTO == null) {
            return ResponseEntity.status(401).body(Map.of(
                "success", false,
                "message", "Debes iniciar sesión para eliminar publicaciones"
            ));
        }

        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Publicacion> publicacionOptional = publicacionService.obtenerPublicacionPorId(id);
            
            if (usuarioOptional.isEmpty() || publicacionOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Usuario o publicación no encontrados"
                ));
            }

            Usuario usuario = usuarioOptional.get();
            Publicacion publicacion = publicacionOptional.get();
            
            // Verificar que el usuario sea el propietario de la publicación
            if (!publicacion.getUsuario().getId().equals(usuario.getId())) {
                return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "No tienes permisos para eliminar esta publicación"
                ));
            }
            
            // Eliminar la publicación (soft delete)
            publicacionService.eliminarPublicacion(id);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Publicación eliminada exitosamente"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al eliminar publicación: " + e.getMessage()
            ));
        }
    }

    /**
     * Actualizar una publicación
     * PUT /api/publicaciones/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPublicacion(@PathVariable @Positive(message = "El ID de la publicación debe ser positivo") Long id,
                                                   @RequestBody Map<String, Object> body,
                                                   HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) {
            return ResponseEntity.status(401).body(Map.of(
                "success", false,
                "message", "Debes iniciar sesión para editar publicaciones"
            ));
        }

        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Publicacion> publicacionOptional = publicacionService.obtenerPublicacionPorId(id);

            if (usuarioOptional.isEmpty() || publicacionOptional.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Usuario o publicación no encontrados"
                ));
            }

            Usuario usuario = usuarioOptional.get();
            Publicacion publicacion = publicacionOptional.get();

            if (!publicacion.getUsuario().getId().equals(usuario.getId())) {
                return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "No tienes permisos para editar esta publicación"
                ));
            }

            if (body.containsKey("texto")) {
                publicacion.setTexto(String.valueOf(body.get("texto")));
            }
            if (body.containsKey("juego")) {
                String juego = String.valueOf(body.get("juego"));
                publicacion.setJuego((juego != null && !juego.isBlank() && !"Seleccionar juego...".equals(juego)) ? juego : null);
            }
            if (body.containsKey("imagen")) {
                publicacion.setImagen(String.valueOf(body.get("imagen")));
            }

            Publicacion actualizada = publicacionService.actualizarPublicacion(publicacion);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "id", actualizada.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al actualizar publicación: " + e.getMessage()
            ));
        }
    }
}
