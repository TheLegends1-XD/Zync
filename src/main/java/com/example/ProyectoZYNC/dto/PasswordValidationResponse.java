package com.example.ProyectoZYNC.dto;

public class PasswordValidationResponse {
    private boolean isSecure;
    private String message;

    public PasswordValidationResponse(boolean isSecure, String message) {
        this.isSecure = isSecure;
        this.message = message;
    }

    public boolean isSecure() {
        return isSecure;
    }

    public void setSecure(boolean secure) {
        isSecure = secure;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}