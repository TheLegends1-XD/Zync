package com.example.ProyectoZYNC.dto;

import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * DTO para mantener compatibilidad con controladores existentes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicacionDTO {

    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 50, message = "El nombre de usuario no puede exceder 50 caracteres")
    private String usuario;

    @NotBlank(message = "El contenido de la publicación es obligatorio")
    @Size(max = 2000, message = "El contenido no puede exceder 2000 caracteres")
    private String texto;

    @Size(max = 500, message = "La URL de la imagen no puede exceder 500 caracteres")
    private String imagen;

    @Min(value = 0, message = "El número de likes no puede ser negativo")
    @Max(value = 1000000, message = "El número de likes no puede exceder 1,000,000")
    private Integer likes;

    private Boolean liked;

    private List<String> comentarios;

    @Size(max = 100, message = "El nombre del juego no puede exceder 100 caracteres")
    private String juego;

    private String tiempo;

    @Size(max = 255, message = "La URL del avatar no puede exceder 255 caracteres")
    private String userAvatar;

    // Constructor para compatibilidad con código existente
    public PublicacionDTO(Long id, String usuario, String texto, String imagen, int likes,
                         boolean liked, String juego, String tiempo, String userAvatar) {
        this.id = id;
        this.usuario = usuario;
        this.texto = texto;
        this.imagen = imagen;
        this.likes = likes;
        this.liked = liked;
        this.juego = juego;
        this.tiempo = tiempo;
        this.userAvatar = userAvatar;
    }

    /**
     * Convertir de Publicacion entity a DTO
     */
    public static PublicacionDTO fromEntity(Publicacion publicacion) {
        if (publicacion == null) return null;

        PublicacionDTO dto = new PublicacionDTO();
        dto.setId(publicacion.getId());
        dto.setTexto(publicacion.getTexto());
        dto.setImagen(publicacion.getImagen());
        dto.setLikes(publicacion.getLikes());
        dto.setLiked(false); // Por defecto, se puede implementar lógica específica
        dto.setJuego(publicacion.getJuego());

        // Asegurarse de que el usuario no sea null antes de acceder a sus propiedades
        if (publicacion.getUsuario() != null) {
            dto.setUsuario(publicacion.getUsuario().getUsername());
            dto.setUserAvatar(publicacion.getUsuario().getAvatar());
        } else {
            dto.setUsuario("Usuario Desconocido");
            dto.setUserAvatar("/img/default-avatar.png"); // Avatar por defecto
        }

        // Calcular el tiempo de forma más robusta
        if (publicacion.getCreatedAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            Duration duration = Duration.between(publicacion.getCreatedAt(), now);

            if (duration.toMinutes() < 1) {
                dto.setTiempo("Ahora");
            } else if (duration.toHours() < 1) {
                dto.setTiempo("Hace " + duration.toMinutes() + " minutos");
            } else if (duration.toDays() < 1) {
                dto.setTiempo("Hace " + duration.toHours() + " horas");
            } else if (duration.toDays() < 30) {
                dto.setTiempo("Hace " + duration.toDays() + " días");
            } else {
                dto.setTiempo(publicacion.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        } else {
            dto.setTiempo("Fecha desconocida");
        }

        // Convertir comentarios a lista de strings (simplificado)
        if (publicacion.getComentarios() != null) {
            dto.setComentarios(publicacion.getComentarios().stream()
                .map(c -> c.getContenido())
                .toList());
        }

        return dto;
    }

    /**
     * Convertir de DTO a Publicacion entity (requiere usuario)
     */
    public Publicacion toEntity(Usuario usuarioEntity) {
        Publicacion publicacion = new Publicacion();
        publicacion.setId(this.id);
        publicacion.setTexto(this.texto);
        publicacion.setImagen(this.imagen);
        publicacion.setLikes(this.likes);
        publicacion.setJuego(this.juego);
        publicacion.setUsuario(usuarioEntity);

        return publicacion;
    }
}
