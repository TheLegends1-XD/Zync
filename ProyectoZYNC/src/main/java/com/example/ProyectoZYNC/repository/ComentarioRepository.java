package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.Comentario;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    /**
     * Buscar comentarios por publicación
     */
    List<Comentario> findByPublicacionAndIsActiveTrueOrderByCreatedAtAsc(Publicacion publicacion);

    /**
     * Buscar comentarios por usuario
     */
    List<Comentario> findByUsuarioAndIsActiveTrueOrderByCreatedAtDesc(Usuario usuario);

    /**
     * Contar comentarios por publicación
     */
    @Query("SELECT COUNT(c) FROM Comentario c WHERE c.publicacion = :publicacion AND c.isActive = true")
    Long countByPublicacion(@Param("publicacion") Publicacion publicacion);

    /**
     * Contar comentarios por usuario
     */
    @Query("SELECT COUNT(c) FROM Comentario c WHERE c.usuario = :usuario AND c.isActive = true")
    Long countByUsuario(@Param("usuario") Usuario usuario);

    /**
     * Buscar comentarios que contengan texto específico
     */
    @Query("SELECT c FROM Comentario c WHERE c.isActive = true AND LOWER(c.contenido) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY c.createdAt DESC")
    List<Comentario> findByContenidoContainingIgnoreCase(@Param("searchTerm") String searchTerm);

    /**
     * Buscar comentarios recientes por publicación
     */
    @Query("SELECT c FROM Comentario c WHERE c.publicacion = :publicacion AND c.isActive = true ORDER BY c.createdAt DESC")
    List<Comentario> findRecentByPublicacion(@Param("publicacion") Publicacion publicacion);

    /**
     * Buscar comentarios por ID de publicación
     */
    List<Comentario> findByPublicacionIdOrderByCreatedAtAsc(Long publicacionId);

    /**
     * Buscar comentarios activos por ID de publicación cargando usuario
     */
    @Query("SELECT c FROM Comentario c JOIN FETCH c.usuario WHERE c.publicacion.id = :publicacionId AND c.isActive = true ORDER BY c.createdAt ASC")
    List<Comentario> findActiveByPublicacionIdFetchUsuario(@Param("publicacionId") Long publicacionId);

    /**
     * Eliminar comentarios por publicación (soft delete)
     */
    @Query("UPDATE Comentario c SET c.isActive = false WHERE c.publicacion = :publicacion")
    void softDeleteByPublicacion(@Param("publicacion") Publicacion publicacion);
}
