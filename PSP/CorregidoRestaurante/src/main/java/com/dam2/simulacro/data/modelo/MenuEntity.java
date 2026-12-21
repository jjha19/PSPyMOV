package com.dam2.simulacro.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * [DADO] Nivel intermedio: pertenece a un Restaurante y tiene muchos Platos.
 */
@Entity
@Table(name = "menus")
@Getter
@Setter
@NoArgsConstructor
public class MenuEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private boolean disponible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurante_id", nullable = false)
    private RestauranteEntity restaurante;

    @OneToMany(
            mappedBy = "menu",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PlatoEntity> platos = new ArrayList<>();

    public void addPlato(PlatoEntity plato) {
        platos.add(plato);
        plato.setMenu(this);
    }
}
