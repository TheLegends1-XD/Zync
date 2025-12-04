package com.example.ProyectoZYNC.model;

public class Juego {
    private String nombre;
    private String imagen;
    private String espectadores;

    public Juego() {}

    public Juego(String nombre, String imagen, String espectadores) {
        this.nombre = nombre;
        this.imagen = imagen;
        this.espectadores = espectadores;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getEspectadores() { return espectadores; }
    public void setEspectadores(String espectadores) { this.espectadores = espectadores; }
}