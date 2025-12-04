package com.example.ProyectoZYNC.repository;

import com.example.ProyectoZYNC.model.Clip;
import com.example.ProyectoZYNC.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClipRepository extends JpaRepository<Clip, Long> {
    @Query("SELECT c FROM Clip c WHERE c.usuario = :usuario AND c.isActive = true ORDER BY c.createdAt DESC")
    List<Clip> findByUsuario(@Param("usuario") Usuario usuario);
    List<Clip> findTop10ByIsActiveTrueOrderByCreatedAtDesc();
    List<Clip> findTop50ByIsActiveTrueOrderByCreatedAtDesc();
}
