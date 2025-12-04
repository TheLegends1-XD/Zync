package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.config.JwtUtil;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioRestController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public UsuarioRestController(UsuarioService usuarioService, JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@Valid @RequestBody Usuario usuario, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Errores de validación", "errors", errors));
        }

        try {
            Usuario nuevoUsuario = usuarioService.registrarUsuario(usuario);
            String token = jwtUtil.generateToken(nuevoUsuario.getUsername(), nuevoUsuario.getRole().name());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Usuario creado exitosamente", "token", token, "redirect", "/home", "data", nuevoUsuario));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> obtenerUsuarios(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "username") String sortBy, @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Usuario> usuarios = usuarioService.obtenerUsuarios(pageable);
            return ResponseEntity.ok(Map.of("success", true, "data", usuarios.getContent(), "totalElements", usuarios.getTotalElements(), "totalPages", usuarios.getTotalPages(), "currentPage", usuarios.getNumber(), "size", usuarios.getSize()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error al obtener usuarios: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuarioPorId(@PathVariable Long id) {
        try {
            Optional<Usuario> usuario = usuarioService.obtenerUsuarioPorId(id);
            if (usuario.isPresent()) {
                return ResponseEntity.ok(Map.of("success", true, "data", usuario.get()));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error al obtener usuario: " + e.getMessage()));
        }
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> obtenerUsuarioPorUsername(@PathVariable String username) {
        try {
            Optional<Usuario> usuario = usuarioService.obtenerUsuarioPorUsername(username);
            if (usuario.isPresent()) {
                return ResponseEntity.ok(Map.of("success", true, "data", usuario.get()));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error al obtener usuario: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @Valid @RequestBody Usuario usuario, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Errores de validación", "errors", errors));
        }

        try {
            usuario.setId(id);
            Usuario usuarioActualizado = usuarioService.actualizarUsuario(usuario);
            return ResponseEntity.ok(Map.of("success", true, "message", "Usuario actualizado exitosamente", "data", usuarioActualizado));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            usuarioService.eliminarUsuario(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Usuario eliminado exitosamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/auth")
    public ResponseEntity<?> autenticarUsuario(@RequestBody Map<String, String> credentials) {
        String usernameOrEmail = credentials.get("usernameOrEmail");
        String password = credentials.get("password");

        if (usernameOrEmail == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Username/Email y contraseña son requeridos"));
        }

        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(usernameOrEmail, password));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            Usuario usuario = (Usuario) authentication.getPrincipal();
            String token = jwtUtil.generateToken(usuario.getUsername(), usuario.getRole().name());
            return ResponseEntity.ok(Map.of("success", true, "message", "Autenticación exitosa", "token", token, "user", usuario));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "message", "Credenciales inválidas"));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> buscarUsuarios(@RequestParam String q) {
        try {
            List<Usuario> usuarios = usuarioService.buscarUsuarios(q);
            return ResponseEntity.ok(Map.of("success", true, "data", usuarios, "count", usuarios.size()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error en búsqueda: " + e.getMessage()));
        }
    }

    @PostMapping("/{seguidorId}/seguir/{seguidoId}")
    public ResponseEntity<?> seguirUsuario(@PathVariable Long seguidorId, @PathVariable Long seguidoId) {
        try {
            usuarioService.seguirUsuario(seguidorId, seguidoId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Usuario seguido exitosamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{seguidorId}/seguir/{seguidoId}")
    public ResponseEntity<?> dejarDeSeguirUsuario(@PathVariable Long seguidorId, @PathVariable Long seguidoId) {
        try {
            usuarioService.dejarDeSeguirUsuario(seguidorId, seguidoId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Dejaste de seguir al usuario"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/check-username/{username}")
    public ResponseEntity<?> verificarUsername(@PathVariable String username) {
        boolean existe = usuarioService.existeUsername(username);
        return ResponseEntity.ok(Map.of("success", true, "available", !existe, "message", existe ? "Username no disponible" : "Username disponible"));
    }

    @GetMapping("/check-email/{email}")
    public ResponseEntity<?> verificarEmail(@PathVariable String email) {
        boolean existe = usuarioService.existeEmail(email);
        return ResponseEntity.ok(Map.of("success", true, "available", !existe, "message", existe ? "Email no disponible" : "Email disponible"));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> obtenerEstadisticas() {
        try {
            Long totalUsuarios = usuarioService.contarUsuariosActivos();
            List<Usuario> usuariosPopulares = usuarioService.obtenerUsuariosPopulares();
            return ResponseEntity.ok(Map.of("success", true, "data", Map.of("totalUsuarios", totalUsuarios, "usuariosPopulares", usuariosPopulares.subList(0, Math.min(5, usuariosPopulares.size())))));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error al obtener estadísticas: " + e.getMessage()));
        }
    }
}
