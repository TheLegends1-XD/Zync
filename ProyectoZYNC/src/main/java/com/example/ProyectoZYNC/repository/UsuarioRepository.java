package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    /**
     * Buscar usuario por username
     */
    Optional<Usuario> findByUsername(String username);
    
    /**
     * Buscar usuario por email
     */
    Optional<Usuario> findByEmail(String email);
    
    /**
     * Buscar usuario por username o email
     */
    @Query("SELECT u FROM Usuario u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
    Optional<Usuario> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
    
    /**
     * Verificar si existe un usuario con el username dado
     */
    boolean existsByUsername(String username);
    
    /**
     * Verificar si existe un usuario con el email dado
     */
    boolean existsByEmail(String email);
    
    /**
     * Buscar usuarios activos
     */
    List<Usuario> findByIsActiveTrue();
    List<Usuario> findByIsActiveFalse();
    
    /**
     * Buscar usuarios por juego favorito
     */
    List<Usuario> findByJuegoFavorito(String juegoFavorito);
    
    /**
     * Buscar usuarios con más seguidores
     */
    @Query("SELECT u FROM Usuario u WHERE u.isActive = true ORDER BY u.followers DESC")
    List<Usuario> findTopUsersByFollowers();
    
    /**
     * Buscar usuarios por nombre de usuario que contenga el texto
     */
    @Query("SELECT u FROM Usuario u WHERE u.isActive = true AND LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Usuario> findByUsernameContainingIgnoreCase(@Param("searchTerm") String searchTerm);
    
    /**
     * Contar usuarios activos
     */
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.isActive = true")
    Long countActiveUsers();

    /**
     * Contar usuarios inactivos
     */
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.isActive = false")
    Long countInactiveUsers();

    /**
     * Contar usuarios nuevos en un período
     */
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Obtener usuarios con más publicaciones
     */
    @Query("SELECT u FROM Usuario u ORDER BY SIZE(u.publicaciones) DESC")
    List<Usuario> findTopUsersByPosts();
}
