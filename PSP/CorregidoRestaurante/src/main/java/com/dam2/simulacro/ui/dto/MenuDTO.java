package com.dam2.simulacro.ui.dto;

import java.util.List;

/** [DADO] */
public record MenuDTO(
        String nombre,
        boolean disponible,
        List<PlatoDTO> platos
) {
}
