package com.dam2.simulacro.ui.dto.login;

public record RegistroRequest(
        String username,
        String password,
        String email,
        String nombre
) {
}