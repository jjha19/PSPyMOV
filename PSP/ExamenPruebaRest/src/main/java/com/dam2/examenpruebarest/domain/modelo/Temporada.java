package com.dam2.examenpruebarest.domain.modelo;

import java.util.List;

public record Temporada(
        Long id,
        Integer numero,
        Integer anioEstreno,
        List<Episodio> episodios
) {
}
