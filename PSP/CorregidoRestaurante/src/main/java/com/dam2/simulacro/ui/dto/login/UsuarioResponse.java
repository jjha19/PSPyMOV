package com.dam2.simulacro.ui.dto.login;

public record UsuarioResponse(
        Long id,
        String username,
        String email,
        String nombre,
        boolean activado
) {
}