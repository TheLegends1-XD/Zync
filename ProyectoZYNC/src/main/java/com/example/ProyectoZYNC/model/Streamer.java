package com.example.ProyectoZYNC.model;

public class Streamer {
    private String nombre;
    private String avatar;
    private String estado;
    private String juego;
    private String espectadores;

    public Streamer() {}

    public Streamer(String nombre, String avatar, String estado, String juego, String espectadores) {
        this.nombre = nombre;
        this.avatar = avatar;
        this.estado = estado;
        this.juego = juego;
        this.espectadores = espectadores;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getJuego() { return juego; }
    public void setJuego(String juego) { this.juego = juego; }

    public String getEspectadores() { return espectadores; }
    public void setEspectadores(String espectadores) { this.espectadores = espectadores; }
}