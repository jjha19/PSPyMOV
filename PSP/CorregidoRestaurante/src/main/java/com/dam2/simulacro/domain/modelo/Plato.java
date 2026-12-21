package com.dam2.simulacro.domain.modelo;

/** [DADO] */
public record Plato(
        Long id,
        String nombre,
        String categoria,
        Double precio,
        boolean vegetariano
) {
}
