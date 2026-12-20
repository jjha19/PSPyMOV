package com.dam2.examenpruebarest.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * NIVEL 2 (intermedio): una Temporada pertenece a UNA Serie
 * y tiene MUCHOS Episodios. Por eso tiene las dos anotaciones:
 *   - @ManyToOne  hacia arriba (su padre, la Serie)
 *   - @OneToMany  hacia abajo  (sus hijos, los Episodios)
 */
@Entity
@Table(name = "temporadas")
@Getter
@Setter
@NoArgsConstructor
public class TemporadaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    private Integer anioEstreno;

    /*
     * Lado "dueño" de la relación Serie-Temporada: aquí está la FK.
     * @JoinColumn(name = "serie_id") -> columna serie_id en la tabla temporadas.
     * LAZY: la serie no se carga de la BD hasta que se use.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serie_id", nullable = false)
    private SerieEntity serie;

    // Lado inverso de Temporada-Episodio (mappedBy = atributo "temporada" de EpisodioEntity)
    @OneToMany(
            mappedBy = "temporada",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<EpisodioEntity> episodios = new ArrayList<>();

    public void addEpisodio(EpisodioEntity episodio) {
        episodios.add(episodio);
        episodio.setTemporada(this);
    }
}
