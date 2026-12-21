package com.dam2.simulacro.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * [DADO] Raíz del modelo:  Restaurante (1) ──< Menu (N) ──< Plato (N)
 */
@Entity
@Table(name = "restaurantes")
@Getter
@Setter
@NoArgsConstructor
public class RestauranteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String ciudad;

    @OneToMany(
            mappedBy = "restaurante",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MenuEntity> menus = new ArrayList<>();

    public void addMenu(MenuEntity menu) {
        menus.add(menu);
        menu.setRestaurante(this);
    }
}
