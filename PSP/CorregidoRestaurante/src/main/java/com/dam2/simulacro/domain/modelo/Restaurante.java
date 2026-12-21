package com.dam2.simulacro.domain.modelo;

import java.util.List;

/** [DADO] Lo que se devuelve en las respuestas. */
public record Restaurante(
        Long id,
        String nombre,
        String ciudad,
        List<Menu> menus
) {
}
