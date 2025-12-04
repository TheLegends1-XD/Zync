package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.PasswordValidationResponse;
import com.example.ProyectoZYNC.service.PasswordValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/validate-password")
public class PasswordValidationController {

    private final PasswordValidationService passwordValidationService;

    @Autowired
    public PasswordValidationController(PasswordValidationService passwordValidationService) {
        this.passwordValidationService = passwordValidationService;
    }

    @PostMapping
    public PasswordValidationResponse validatePassword(@RequestBody Map<String, String> payload) {
        String password = payload.get("password");
        boolean isSecure = passwordValidationService.isPasswordSecure(password);
        String message = isSecure ? "La contraseña es segura." : "La contraseña debe tener entre 8 y 20 caracteres, contener al menos una letra mayúscula, una minúscula, un número y un carácter especial.";
        return new PasswordValidationResponse(isSecure, message);
    }
}