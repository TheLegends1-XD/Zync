package com.example.ProyectoZYNC.dto;

import com.example.ProyectoZYNC.model.Role;
import com.example.ProyectoZYNC.model.Usuario;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    
    private Long id;
    
    @NotBlank
    private String username;
    
    @NotBlank
    @Email
    private String email;
    
    private String password;
    
    private String bio;
    
    private String avatar;
    
    private Integer followers;
    
    private Integer following;
    
    private Integer posts;
    
    private String juegoFavorito;
    
    private String twitch;
    
    private String role;
    
    private List<String> followingUsers;
    
    public static UsuarioDTO fromEntity(Usuario usuario) {
        if (usuario == null) return null;
        
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setUsername(usuario.getUsername());
        dto.setEmail(usuario.getEmail());
        dto.setBio(usuario.getBio());
        dto.setAvatar(usuario.getAvatar());
        dto.setFollowers(usuario.getFollowers());
        dto.setFollowing(usuario.getFollowing());
        dto.setPosts(usuario.getPosts());
        dto.setJuegoFavorito(usuario.getJuegoFavorito());
        dto.setTwitch(usuario.getTwitch());
        if (usuario.getRole() != null) {
            dto.setRole(usuario.getRole().name());
        }
        
        return dto;
    }
    
    public Usuario toEntity() {
        Usuario usuario = new Usuario();
        usuario.setId(this.id);
        usuario.setUsername(this.username);
        usuario.setEmail(this.email);
        usuario.setPassword(this.password);
        usuario.setBio(this.bio);
        usuario.setAvatar(this.avatar);
        usuario.setFollowers(this.followers);
        usuario.setFollowing(this.following);
        usuario.setPosts(this.posts);
        usuario.setJuegoFavorito(this.juegoFavorito);
        usuario.setTwitch(this.twitch);
        if (this.role != null) {
            usuario.setRole(Role.valueOf(this.role));
        }
        
        return usuario;
    }
}
