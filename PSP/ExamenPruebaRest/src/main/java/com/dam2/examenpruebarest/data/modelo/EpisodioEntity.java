package com.dam2.examenpruebarest.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * NIVEL 3 (hoja): un Episodio pertenece a UNA Temporada.
 * No tiene hijos, así que solo tiene el @ManyToOne hacia su padre.
 */
@Entity
@Table(name = "episodios")
@Getter
@Setter
@NoArgsConstructor
public class EpisodioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false)
    private String titulo;

    private Integer duracionMinutos;

    private Double valoracion;

    // Lado dueño: crea la columna temporada_id en la tabla episodios
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "temporada_id", nullable = false)
    private TemporadaEntity temporada;
}
