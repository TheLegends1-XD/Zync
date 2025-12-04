package com.example.ProyectoZYNC.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "comentarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El contenido del comentario es obligatorio")
    @Size(max = 1000, message = "El comentario no puede exceder 1000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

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
    @NotNull(message = "El comentario debe tener un usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publicacion_id", nullable = false)
    @NotNull(message = "El comentario debe estar asociado a una publicación")
    private Publicacion publicacion;

    // Métodos de utilidad
    public String getUsuarioNombre() {
        return (this.usuario != null) ? this.usuario.getUsername() : null;
    }

    public String getUsuarioAvatar() {
        return (this.usuario != null) ? this.usuario.getAvatar() : null;
    }

    public String getTiempoRelativo() {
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
