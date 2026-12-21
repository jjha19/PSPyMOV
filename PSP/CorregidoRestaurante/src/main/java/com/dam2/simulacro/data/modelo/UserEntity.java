package com.dam2.simulacro.data.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * [DADO] Usuario de la aplicación.
 *  - password: se guarda CIFRADA (usa el PasswordEncoder de PasswordConfig).
 *  - codigoActivacion: código que se manda por correo al registrarse.
 *  - activado: false hasta que el usuario usa ese código.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false)
    private String email;

    private String nombre;

    @Column(unique = true)
    private String codigoActivacion;

    private boolean activado;
}
