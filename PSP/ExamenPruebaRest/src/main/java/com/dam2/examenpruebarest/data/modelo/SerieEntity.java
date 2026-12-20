package com.dam2.examenpruebarest.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * NIVEL 1 (raíz): una Serie tiene muchas Temporadas.
 *
 *   Serie (1) ──< Temporada (N) ──< Episodio (N)
 *
 * Es la única entidad que tiene Repository: al guardar/borrar una Serie,
 * gracias a la cascada, se guardan/borran también sus temporadas y episodios.
 */
@Entity
@Table(name = "series")
@Getter
@Setter
@NoArgsConstructor
public class SerieEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String plataforma;

    /*
     * Lado "inverso" de la relación (el que NO tiene la FK).
     *  - mappedBy = "serie": el nombre del ATRIBUTO en TemporadaEntity que
     *    tiene el @ManyToOne. Ese lado es el "dueño" y crea la columna serie_id.
     *  - cascade = ALL: save/delete de la serie se propaga a sus temporadas.
     *  - orphanRemoval = true: si quitas una temporada de esta lista,
     *    se BORRA de la base de datos (útil en el update con clear()).
     */
    @OneToMany(
            mappedBy = "serie",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<TemporadaEntity> temporadas = new ArrayList<>();

    /*
     * Método "helper": mantiene SINCRONIZADOS los dos lados de la relación.
     * Si solo añadieras a la lista y no hicieras temporada.setSerie(this),
     * la columna serie_id quedaría a NULL (y falla por nullable = false).
     */
    public void addTemporada(TemporadaEntity temporada) {
        temporadas.add(temporada);
        temporada.setSerie(this);
    }
}
