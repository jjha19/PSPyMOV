package com.dam2.examenpruebarest.ui.dto;

public record RegistroRequest(
        String username,
        String password,
        String email,
        String nombre
) {
}