package com.dam2.examenpruebarest.domain.modelo;

public record Usuario(
        Long id,
        String username,
        String email,
        String nombre,
        boolean activado
) {
}