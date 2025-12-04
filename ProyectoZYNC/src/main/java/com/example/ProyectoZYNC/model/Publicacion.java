package com.example.ProyectoZYNC.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "publicaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El contenido de la publicación es obligatorio")
    @Size(max = 2000, message = "El contenido no puede exceder 2000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;

    @Size(max = 500, message = "La URL de la imagen no puede exceder 500 caracteres")
    @Column(name = "imagen_url")
    private String imagen;

    @Min(value = 0, message = "El número de likes no puede ser negativo")
    @Max(value = 1000000, message = "El número de likes no puede exceder 1,000,000")
    @Column(name = "likes_count", columnDefinition = "INT DEFAULT 0")
    private Integer likes = 0;

    @Size(max = 100, message = "El nombre del juego no puede exceder 100 caracteres")
    @Column(name = "juego_relacionado", length = 100)
    private String juego;

    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT true")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relaciones
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "La publicación debe tener un usuario")
    private Usuario usuario;

    @OneToMany(mappedBy = "publicacion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comentario> comentarios;

    @OneToMany(mappedBy = "publicacion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Like> likesEntities;

    // Métodos de utilidad
    public void incrementLikes() {
        this.likes = (this.likes == null) ? 1 : this.likes + 1;
    }

    public void decrementLikes() {
        this.likes = (this.likes == null || this.likes <= 0) ? 0 : this.likes - 1;
    }

    public int getComentariosCount() {
        return (this.comentarios != null) ? this.comentarios.size() : 0;
    }

    // Método para obtener el nombre del usuario (para compatibilidad)
    public String getUsuarioNombre() {
        return (this.usuario != null) ? this.usuario.getUsername() : null;
    }

    // Método para obtener el avatar del usuario (para compatibilidad)
    public String getUserAvatar() {
        return (this.usuario != null) ? this.usuario.getAvatar() : null;
    }

    // Método para obtener tiempo relativo (para compatibilidad)
    public String getTiempo() {
        if (this.createdAt == null) return "Ahora";

        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(this.createdAt, now).toMinutes();

        if (minutes < 1) return "Ahora";
        if (minutes < 60) return "Hace " + minutes + " minutos";

        long hours = minutes / 60;
        if (hours < 24) return "Hace " + hours + " horas";

        long days = hours / 24;
        return "Hace " + days + " días";
    }
}