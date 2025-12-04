package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PublicacionRepository extends JpaRepository<Publicacion, Long> {

    /**
     * Buscar publicaciones por usuario, cargando también la información del usuario.
     */
    @Query("SELECT DISTINCT p FROM Publicacion p JOIN FETCH p.usuario LEFT JOIN FETCH p.comentarios WHERE p.usuario = :usuario AND p.isActive = true ORDER BY p.createdAt DESC")
    List<Publicacion> findByUsuarioAndIsActiveTrueOrderByCreatedAtDesc(@Param("usuario") Usuario usuario);

    /**
     * Buscar publicaciones activas ordenadas por fecha, cargando también la información del usuario y los comentarios.
     * Esto soluciona la LazyInitializationException.
     */
    @Query(value = "SELECT p FROM Publicacion p JOIN FETCH p.usuario LEFT JOIN FETCH p.comentarios WHERE p.isActive = true",
           countQuery = "SELECT COUNT(p) FROM Publicacion p WHERE p.isActive = true")
    Page<Publicacion> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Buscar publicaciones por juego
     */
    List<Publicacion> findByJuegoAndIsActiveTrueOrderByCreatedAtDesc(String juego);

    /**
     * Buscar publicaciones que contengan texto específico
     */
    @Query("SELECT p FROM Publicacion p WHERE p.isActive = true AND LOWER(p.texto) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY p.createdAt DESC")
    List<Publicacion> findByTextoContainingIgnoreCase(@Param("searchTerm") String searchTerm);

    /**
     * Buscar publicaciones más populares (con más likes)
     */
    @Query("SELECT p FROM Publicacion p WHERE p.isActive = true ORDER BY p.likes DESC, p.createdAt DESC")
    Page<Publicacion> findMostPopular(Pageable pageable);

    /**
     * Buscar publicaciones recientes (últimas 24 horas)
     */
    @Query("SELECT p FROM Publicacion p WHERE p.isActive = true AND p.createdAt >= :since ORDER BY p.createdAt DESC")
    List<Publicacion> findRecentPublications(@Param("since") LocalDateTime since);

    /**
     * Contar publicaciones por usuario
     */
    @Query("SELECT COUNT(p) FROM Publicacion p WHERE p.usuario = :usuario AND p.isActive = true")
    Long countByUsuario(@Param("usuario") Usuario usuario);

    /**
     * Buscar publicaciones con imágenes
     */
    @Query("SELECT p FROM Publicacion p WHERE p.isActive = true AND p.imagen IS NOT NULL AND p.imagen != '' ORDER BY p.createdAt DESC")
    List<Publicacion> findWithImages();

    /**
     * Buscar publicaciones por rango de fechas
     */
    @Query("SELECT p FROM Publicacion p WHERE p.isActive = true AND p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Publicacion> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Contar total de publicaciones activas
     */
    @Query("SELECT COUNT(p) FROM Publicacion p WHERE p.isActive = true")
    Long countActivePublications();

    /**
     * Contar publicaciones inactivas
     */
    @Query("SELECT COUNT(p) FROM Publicacion p WHERE p.isActive = false")
    Long countInactivePublications();

    /**
     * Contar publicaciones nuevas en un período
     */
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Obtener publicaciones con más likes (cargando usuario para evitar LazyInitialization en vistas)
     */
    @Query("SELECT p FROM Publicacion p JOIN FETCH p.usuario WHERE p.isActive = true ORDER BY p.likes DESC")
    List<Publicacion> findTopByOrderByLikesDesc();
}
