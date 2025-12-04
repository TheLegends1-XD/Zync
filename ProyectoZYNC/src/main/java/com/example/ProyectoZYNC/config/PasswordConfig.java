package com.example.ProyectoZYNC.config;

import org.springframework.context.annotation.Configuration;

/**
 * La configuración del PasswordEncoder se ha movido a SecurityConfig
 * para centralizar la configuración de seguridad.
 * Este archivo se mantiene para evitar errores si otras partes del código
 * aún lo referencian, pero su contenido ha sido eliminado.
 */
@Configuration
public class PasswordConfig {
    // El bean de PasswordEncoder ahora se define en SecurityConfig.
}
