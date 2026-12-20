package com.dam2.examenpruebarest.ui.dto;

public record UsuarioResponse(
        Long id,
        String username,
        String email,
        String nombre,
        boolean activado
) {
}