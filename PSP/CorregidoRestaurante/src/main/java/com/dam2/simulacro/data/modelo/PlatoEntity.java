package com.dam2.simulacro.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * [DADO] Hoja: pertenece a un Menu.
 * categoria: "ENTRANTE", "PRINCIPAL" o "POSTRE" (se valida en la lógica, no aquí).
 */
@Entity
@Table(name = "platos")
@Getter
@Setter
@NoArgsConstructor
public class PlatoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private Double precio;

    private boolean vegetariano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private MenuEntity menu;
}
