package com.example.ProyectoZYNC.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * DTO para comentarios con validaciones
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComentarioDTO {

    @NotBlank(message = "El contenido del comentario es obligatorio")
    @Size(max = 1000, message = "El comentario no puede exceder 1000 caracteres")
    private String texto;

    private Long publicacionId;
    private String usuario;
    private String fechaCreacion;
}
