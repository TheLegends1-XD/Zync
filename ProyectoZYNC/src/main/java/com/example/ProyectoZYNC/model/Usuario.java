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
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Column(nullable = false)
    private String password;

    @Size(max = 255, message = "La biografía no puede exceder los 255 caracteres")
    @Column(length = 255)
    private String bio;

    @Size(max = 100, message = "El nombre de usuario de Twitch no puede exceder los 100 caracteres")
    @Column(length = 100)
    private String twitch;

    @Min(value = 0, message = "El número de seguidores no puede ser negativo")
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer followers = 0;

    @Min(value = 0, message = "El número de seguidos no puede ser negativo")
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer following = 0;

    @Min(value = 0, message = "El número de posts no puede ser negativo")
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer posts = 0;

    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT true")
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Size(max = 100, message = "El juego favorito no puede exceder 100 caracteres")
    @Column(name = "juego_favorito", length = 100)
    private String juegoFavorito;

    @Size(max = 500, message = "La URL del avatar no puede exceder 500 caracteres")
    @Column(length = 500)
    private String avatar;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relación OneToOne con UserSettings para eliminación en cascada
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private UserSettings userSettings;

    // Relaciones OneToMany
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Publicacion> publicaciones;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comentario> comentarios;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Like> likes;

    // Métodos de utilidad
    public void incrementFollowers() {
        this.followers = (this.followers == null) ? 1 : this.followers + 1;
    }

    public void decrementFollowers() {
        this.followers = (this.followers == null || this.followers <= 0) ? 0 : this.followers - 1;
    }

    public void incrementFollowing() {
        this.following = (this.following == null) ? 1 : this.following + 1;
    }

    public void decrementFollowing() {
        this.following = (this.following == null || this.following <= 0) ? 0 : this.following - 1;
    }

    public void incrementPosts() {
        this.posts = (this.posts == null) ? 1 : this.posts + 1;
    }

    public void decrementPosts() {
        this.posts = (this.posts == null || this.posts <= 0) ? 0 : this.posts - 1;
    }
}
