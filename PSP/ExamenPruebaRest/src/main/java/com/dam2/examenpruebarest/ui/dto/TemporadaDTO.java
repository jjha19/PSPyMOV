package com.dam2.examenpruebarest.ui.dto;

import java.util.List;

public record TemporadaDTO(
        Integer numero,
        Integer anioEstreno,
        List<EpisodioDTO> episodios
) {
}
