package com.dam2.examenpruebarest.domain.modelo;

public record Episodio(
        Long id,
        Integer numero,
        String titulo,
        Integer duracionMinutos,
        Double valoracion
) {
}
