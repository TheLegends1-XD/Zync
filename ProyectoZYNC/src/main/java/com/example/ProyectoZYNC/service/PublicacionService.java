package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.Comentario;
import com.example.ProyectoZYNC.model.Like;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.repository.ComentarioRepository;
import com.example.ProyectoZYNC.repository.LikeRepository;
import com.example.ProyectoZYNC.repository.PublicacionRepository;
import com.example.ProyectoZYNC.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PublicacionService {

    @Autowired
    private PublicacionRepository publicacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private ComentarioRepository comentarioRepository;

    // ==================== OPERACIONES CRUD ====================

    /**
     * Crear una nueva publicación
     */
    public Publicacion crearPublicacion(Publicacion publicacion) {
        // Validar que el usuario existe
        if (publicacion.getUsuario() == null || publicacion.getUsuario().getId() == null) {
            throw new RuntimeException("La publicación debe tener un usuario válido");
        }

        Usuario usuario = usuarioRepository.findById(publicacion.getUsuario().getId())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Establecer valores por defecto
        if (publicacion.getLikes() == null) publicacion.setLikes(0);
        if (publicacion.getIsActive() == null) publicacion.setIsActive(true);

        // Guardar publicación
        Publicacion nuevaPublicacion = publicacionRepository.save(publicacion);

        // Incrementar contador de posts del usuario
        usuario.incrementPosts();
        usuarioRepository.save(usuario);

        return nuevaPublicacion;
    }

    /**
     * Obtener publicación por ID
     */
    @Transactional(readOnly = true)
    public Optional<Publicacion> obtenerPublicacionPorId(Long id) {
        return publicacionRepository.findById(id);
    }

    /**
     * Obtener todas las publicaciones activas con paginación
     */
    @Transactional(readOnly = true)
    public Page<Publicacion> obtenerPublicacionesActivas(Pageable pageable) {
        Page<Publicacion> publicaciones = publicacionRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
        // Forzar la inicialización de los comentarios dentro de la transacción
        publicaciones.forEach(publicacion -> publicacion.getComentarios().size());
        return publicaciones;
    }

    /**
     * Obtener publicaciones por usuario
     */
    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Publicacion> publicaciones = publicacionRepository.findByUsuarioAndIsActiveTrueOrderByCreatedAtDesc(usuario);
        // Forzar la inicialización de los comentarios dentro de la transacción
        publicaciones.forEach(publicacion -> publicacion.getComentarios().size());
        return publicaciones;
    }

    /**
     * Actualizar publicación
     */
    public Publicacion actualizarPublicacion(Publicacion publicacion) {
        // Verificar que la publicación existe
        if (!publicacionRepository.existsById(publicacion.getId())) {
            throw new RuntimeException("Publicación no encontrada con ID: " + publicacion.getId());
        }

        return publicacionRepository.save(publicacion);
    }

    /**
     * Eliminar publicación (soft delete)
     */
    public void eliminarPublicacion(Long id) {
        Publicacion publicacion = publicacionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Publicación no encontrada con ID: " + id));

        publicacion.setIsActive(false);
        publicacionRepository.save(publicacion);

        // Decrementar contador de posts del usuario
        Usuario usuario = publicacion.getUsuario();
        if (usuario != null) {
            usuario.decrementPosts();
            usuarioRepository.save(usuario);
        }
    }

    /**
     * Eliminar publicación permanentemente
     */
    public void eliminarPublicacionPermanente(Long id) {
        Publicacion publicacion = publicacionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Publicación no encontrada con ID: " + id));

        // Decrementar contador de posts del usuario
        Usuario usuario = publicacion.getUsuario();
        if (usuario != null) {
            usuario.decrementPosts();
            usuarioRepository.save(usuario);
        }

        publicacionRepository.deleteById(id);
    }

    // ==================== OPERACIONES DE NEGOCIO ====================

    /**
     * Dar like a una publicación
     */
    public void darLike(Long publicacionId, Long usuarioId) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
            .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar si el usuario ya dio like
        if (!likeRepository.existsByUsuarioIdAndPublicacionId(usuarioId, publicacionId)) {
            Like like = new Like();
            like.setPublicacion(publicacion);
            like.setUsuario(usuario);
            likeRepository.save(like);
            publicacion.incrementLikes();
            publicacionRepository.save(publicacion);
        }
    }

    /**
     * Quitar like de una publicación
     */
    public void quitarLike(Long publicacionId, Long usuarioId) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
            .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));
        usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar si el usuario ya dio like
        if (likeRepository.existsByUsuarioIdAndPublicacionId(usuarioId, publicacionId)) {
            likeRepository.deleteByUsuarioIdAndPublicacionId(usuarioId, publicacionId);
            publicacion.decrementLikes();
            publicacionRepository.save(publicacion);
        }
    }

    /**
     * Buscar publicaciones por término
     */
    @Transactional(readOnly = true)
    public List<Publicacion> buscarPublicaciones(String searchTerm) {
        return publicacionRepository.findByTextoContainingIgnoreCase(searchTerm);
    }

    /**
     * Obtener publicaciones por juego
     */
    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesPorJuego(String juego) {
        return publicacionRepository.findByJuegoAndIsActiveTrueOrderByCreatedAtDesc(juego);
    }

    /**
     * Obtener publicaciones más populares
     */
    @Transactional(readOnly = true)
    public Page<Publicacion> obtenerPublicacionesPopulares(Pageable pageable) {
        return publicacionRepository.findMostPopular(pageable);
    }

    /**
     * Obtener publicaciones recientes (últimas 24 horas)
     */
    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesRecientes() {
        LocalDateTime hace24Horas = LocalDateTime.now().minusHours(24);
        return publicacionRepository.findRecentPublications(hace24Horas);
    }

    /**
     * Obtener publicaciones con imágenes
     */
    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesConImagenes() {
        return publicacionRepository.findWithImages();
    }

    /**
     * Contar publicaciones por usuario
     */
    @Transactional(readOnly = true)
    public Long contarPublicacionesPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return publicacionRepository.countByUsuario(usuario);
    }

    /**
     * Contar total de publicaciones activas
     */
    @Transactional(readOnly = true)
    public Long contarPublicacionesActivas() {
        return publicacionRepository.countActivePublications();
    }

    /**
     * Obtener publicaciones por rango de fechas
     */
    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesPorFechas(LocalDateTime inicio, LocalDateTime fin) {
        return publicacionRepository.findByDateRange(inicio, fin);
    }

    // ==================== OPERACIONES DE LIKES ====================

    /**
     * Verificar si un usuario ya dio like a una publicación
     */
    @Transactional(readOnly = true)
    public boolean usuarioYaDioLike(Long usuarioId, Long publicacionId) {
        return likeRepository.existsByUsuarioIdAndPublicacionId(usuarioId, publicacionId);
    }

    /**
     * Contar likes de una publicación
     */
    @Transactional(readOnly = true)
    public Long contarLikes(Long publicacionId) {
        return likeRepository.countByPublicacionId(publicacionId);
    }

    // ==================== OPERACIONES DE COMENTARIOS ====================

    /**
     * Agregar comentario a una publicación
     */
    public Comentario agregarComentario(Comentario comentario) {
        return comentarioRepository.save(comentario);
    }

    /**
     * Obtener comentarios de una publicación
     */
    @Transactional(readOnly = true)
    public List<Comentario> obtenerComentarios(Long publicacionId) {
        return comentarioRepository.findActiveByPublicacionIdFetchUsuario(publicacionId);
    }

    /**
     * Eliminar comentario
     */
    public void eliminarComentario(Long comentarioId) {
        comentarioRepository.deleteById(comentarioId);
    }

    // ==================== REPORTES Y ESTADÍSTICAS ====================

    @Transactional(readOnly = true)
    public Long contarPublicacionesNuevasPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return publicacionRepository.countByCreatedAtBetween(fechaInicio, fechaFin);
    }

    @Transactional(readOnly = true)
    public Long contarPublicacionesInactivas() {
        return publicacionRepository.countInactivePublications();
    }

    @Transactional(readOnly = true)
    public List<Publicacion> obtenerPublicacionesConMasLikes(int limit) {
        return publicacionRepository.findTopByOrderByLikesDesc().stream().limit(limit).collect(Collectors.toList());
    }
}
