package com.dam2.simulacro.ui.dto;

import java.util.List;

/** [DADO] Body de POST/PUT de restaurantes (sin ids). */
public record RestauranteDTO(
        String nombre,
        String ciudad,
        List<MenuDTO> menus
) {
}
