package com.dam2.simulacro.ui.controllers;

import com.dam2.simulacro.domain.service.AuthService;
import com.dam2.simulacro.ui.dto.login.MensajeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class ActivacionController {

    private final AuthService authService;

    public ActivacionController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/activar")
    public ResponseEntity<MensajeResponse> activar(
            @RequestParam String codigo) {

        authService.activar(codigo);
        return ResponseEntity.ok(
                new MensajeResponse("Cuenta activada correctamente")
        );
    }
}