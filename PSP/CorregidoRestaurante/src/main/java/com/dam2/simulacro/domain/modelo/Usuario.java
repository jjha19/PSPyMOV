package com.dam2.simulacro.domain.modelo;

public record Usuario(
        Long id,
        String username,
        String email,
        String nombre,
        boolean activado
) {
}