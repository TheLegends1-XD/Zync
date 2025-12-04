package com.example.ProyectoZYNC.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "user_settings")
public class UserSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "Las configuraciones deben estar asociadas a un usuario")
    private Usuario usuario;
    
    @Column(name = "dark_mode", nullable = false)
    private Boolean darkMode = true;
    
    @Column(name = "notifications", nullable = false)
    private Boolean notifications = true;
    
    @Column(name = "public_profile", nullable = false)
    private Boolean publicProfile = true;
    
    @Column(name = "sounds", nullable = false)
    private Boolean sounds = true;
    
    @Column(name = "language", nullable = false, length = 5)
    private String language = "es";
    
    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;
    
    @Column(name = "auto_play_videos", nullable = false)
    private Boolean autoPlayVideos = false;
    
    // Constructores
    public UserSettings() {}
    
    public UserSettings(Usuario usuario) {
        this.usuario = usuario;
        this.darkMode = true;
        this.notifications = true;
        this.publicProfile = true;
        this.sounds = true;
        this.language = "es";
        this.emailNotifications = true;
        this.autoPlayVideos = false;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }
    
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    public Boolean getDarkMode() {
        return darkMode;
    }
    
    public void setDarkMode(Boolean darkMode) {
        this.darkMode = darkMode;
    }
    
    public Boolean getNotifications() {
        return notifications;
    }
    
    public void setNotifications(Boolean notifications) {
        this.notifications = notifications;
    }
    
    public Boolean getPublicProfile() {
        return publicProfile;
    }
    
    public void setPublicProfile(Boolean publicProfile) {
        this.publicProfile = publicProfile;
    }
    
    public Boolean getSounds() {
        return sounds;
    }
    
    public void setSounds(Boolean sounds) {
        this.sounds = sounds;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public Boolean getEmailNotifications() {
        return emailNotifications;
    }
    
    public void setEmailNotifications(Boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }
    
    public Boolean getAutoPlayVideos() {
        return autoPlayVideos;
    }
    
    public void setAutoPlayVideos(Boolean autoPlayVideos) {
        this.autoPlayVideos = autoPlayVideos;
    }
    
    @Override
    public String toString() {
        return "UserSettings{" +
                "id=" + id +
                ", usuario=" + (usuario != null ? usuario.getUsername() : null) +
                ", darkMode=" + darkMode +
                ", notifications=" + notifications +
                ", publicProfile=" + publicProfile +
                ", sounds=" + sounds +
                ", language='" + language + '\'' +
                ", emailNotifications=" + emailNotifications +
                ", autoPlayVideos=" + autoPlayVideos +
                '}';
    }
}
