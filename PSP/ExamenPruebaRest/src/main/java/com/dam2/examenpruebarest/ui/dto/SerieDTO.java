package com.dam2.examenpruebarest.ui.dto;

import java.util.List;

/**
 * DTO de ENTRADA: lo que el cliente manda en el body del POST/PUT.
 * No lleva id (lo genera la base de datos) ni referencias al padre.
 *
 * Ejemplo de JSON:
 * {
 *   "titulo": "Dark",
 *   "plataforma": "Netflix",
 *   "temporadas": [
 *     { "numero": 1, "anioEstreno": 2017,
 *       "episodios": [
 *         { "numero": 1, "titulo": "Secretos", "duracionMinutos": 51, "valoracion": 8.5 }
 *       ]
 *     }
 *   ]
 * }
 */
public record SerieDTO(
        String titulo,
        String plataforma,
        List<TemporadaDTO> temporadas
) {
}
