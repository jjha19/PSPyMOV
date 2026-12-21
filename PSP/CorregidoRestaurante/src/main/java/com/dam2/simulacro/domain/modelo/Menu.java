package com.dam2.simulacro.domain.modelo;

import java.util.List;

/** [DADO] */
public record Menu(
        Long id,
        String nombre,
        boolean disponible,
        List<Plato> platos
) {
}
