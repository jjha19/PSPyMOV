package com.dam2.examenpruebarest.ui.dto.login;

public record RegistroRequest(
        String username,
        String password,
        String email,
        String nombre
) {
}