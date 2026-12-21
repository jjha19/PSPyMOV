package com.dam2.examenpruebarest.ui.controllers;

import com.dam2.examenpruebarest.ui.dto.login.MensajeResponse;
import com.dam2.examenpruebarest.domain.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class ActivacionController {

    private final AuthService authService;

    public ActivacionController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/activar")
    public ResponseEntity<MensajeResponse> activar(
            @RequestParam String codigo) {

        try {
            authService.activar(codigo);

            return ResponseEntity.ok(
                    new MensajeResponse("Cuenta activada correctamente")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new MensajeResponse(e.getMessage()));
        }
    }
}