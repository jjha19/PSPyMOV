package com.dam2.examenpruebarest.domain.modelo;

import java.util.List;

/**
 * Modelo de DOMINIO: lo que devuelve la API (GET).
 * Es un record (inmutable) y NO tiene anotaciones JPA.
 * Fíjate que no tiene referencia "hacia arriba": así no hay
 * bucles infinitos al convertir a JSON (Serie -> Temporada -> Serie -> ...).
 */
public record Serie(
        Long id,
        String titulo,
        String plataforma,
        List<Temporada> temporadas
) {
}
