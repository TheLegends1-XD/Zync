package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.Role;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe: " + usuario.getUsername());
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado: " + usuario.getEmail());
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        if (usuario.getRole() == null) {
            usuario.setRole(Role.USER);
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarUsuario(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
    
    public void actualizarAdmin(Usuario admin) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setRole(Role.ADMIN);
        usuarioRepository.save(admin);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }
    
    @Transactional(readOnly = true)
    public Optional<Usuario> obtenerUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosActivos() {
        return usuarioRepository.findByIsActiveTrue();
    }
    
    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosInactivos() {
        return usuarioRepository.findByIsActiveFalse();
    }

    @Transactional(readOnly = true)
    public Page<Usuario> obtenerUsuarios(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    public void eliminarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));

        usuario.setIsActive(false);
        usuarioRepository.save(usuario);
    }

    public void eliminarUsuarioPermanente(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public List<Usuario> buscarUsuarios(String searchTerm) {
        return usuarioRepository.findByUsernameContainingIgnoreCase(searchTerm);
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosPopulares() {
        return usuarioRepository.findTopUsersByFollowers();
    }

    public void seguirUsuario(Long seguidorId, Long seguidoId) {
        if (seguidorId.equals(seguidoId)) {
            throw new RuntimeException("Un usuario no puede seguirse a sí mismo");
        }

        Usuario seguidor = usuarioRepository.findById(seguidorId)
            .orElseThrow(() -> new RuntimeException("Usuario seguidor no encontrado"));

        Usuario seguido = usuarioRepository.findById(seguidoId)
            .orElseThrow(() -> new RuntimeException("Usuario a seguir no encontrado"));

        seguidor.incrementFollowing();
        seguido.incrementFollowers();

        usuarioRepository.save(seguidor);
        usuarioRepository.save(seguido);
    }

    public void dejarDeSeguirUsuario(Long seguidorId, Long seguidoId) {
        Usuario seguidor = usuarioRepository.findById(seguidorId)
            .orElseThrow(() -> new RuntimeException("Usuario seguidor no encontrado"));

        Usuario seguido = usuarioRepository.findById(seguidoId)
            .orElseThrow(() -> new RuntimeException("Usuario seguido no encontrado"));

        seguidor.decrementFollowing();
        seguido.decrementFollowers();

        usuarioRepository.save(seguidor);
        usuarioRepository.save(seguido);
    }
    
    @Transactional(readOnly = true)
    public Long contarUsuariosActivos() {
        return usuarioRepository.countActiveUsers();
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosPorJuego(String juego) {
        return usuarioRepository.findByJuegoFavorito(juego);
    }

    @Transactional(readOnly = true)
    public Long contarUsuariosNuevosPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return usuarioRepository.countByCreatedAtBetween(fechaInicio, fechaFin);
    }

    @Transactional(readOnly = true)
    public Long contarUsuariosInactivos() {
        return usuarioRepository.countInactiveUsers();
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosConMasPublicaciones(int limit) {
        return usuarioRepository.findTopUsersByPosts().stream().limit(limit).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosConMasSeguidores(int limit) {
        return usuarioRepository.findTopUsersByFollowers().stream().limit(limit).collect(Collectors.toList());
    }
}
