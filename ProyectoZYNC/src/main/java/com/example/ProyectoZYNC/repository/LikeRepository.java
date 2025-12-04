package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.Like;
import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    /**
     * Buscar like por usuario y publicación
     */
    Optional<Like> findByUsuarioAndPublicacion(Usuario usuario, Publicacion publicacion);

    /**
     * Verificar si un usuario ya dio like a una publicación
     */
    boolean existsByUsuarioIdAndPublicacionId(Long usuarioId, Long publicacionId);

    /**
     * Contar likes por publicación
     */
    Long countByPublicacionId(Long publicacionId);

    /**
     * Obtener todos los likes de una publicación
     */
    List<Like> findByPublicacionId(Long publicacionId);

    /**
     * Obtener todos los likes de un usuario
     */
    List<Like> findByUsuarioId(Long usuarioId);

    /**
     * Eliminar like por usuario y publicación
     */
    void deleteByUsuarioIdAndPublicacionId(Long usuarioId, Long publicacionId);

    /**
     * Obtener publicaciones más likeadas
     */
    @Query("SELECT l.publicacion, COUNT(l) as likeCount FROM Like l " +
           "WHERE l.publicacion.isActive = true " +
           "GROUP BY l.publicacion " +
           "ORDER BY likeCount DESC")
    List<Object[]> findMostLikedPublications();

    /**
     * Contar likes totales de un usuario (en sus publicaciones)
     */
    @Query("SELECT COUNT(l) FROM Like l WHERE l.publicacion.usuario.id = :usuarioId")
    Long countLikesByUsuarioPublicaciones(@Param("usuarioId") Long usuarioId);
}
