package com.dam2.simulacro.ui.controllers;

import com.dam2.simulacro.domain.modelo.Usuario;
import com.dam2.simulacro.domain.service.AuthService;
import com.dam2.simulacro.ui.dto.login.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // CORREGIDO: la validación ya la hace AuthService.registrar (con isBlank, que es
    // más completa). Aquí estaba duplicada. Y la consigna pide 201 CON {"mensaje": ...}.
    @PostMapping("/register")
    public ResponseEntity<MensajeResponse> registrar(
            @RequestBody RegistroRequest request) {

        authService.registrar(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse("Registro correcto. Revisa tu correo para activar la cuenta"));
    }

    // CORREGIDO: se recupera changeSessionId() tras un login correcto
    // (cambia el id de sesión para evitar la fijación de sesión).
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {
        Usuario usuario = authService.login(request.username(), request.password(), session);
        httpRequest.changeSessionId();
        return ResponseEntity.ok(
                new UsuarioResponse(
                        usuario.id(),
                        usuario.username(),
                        usuario.email(),
                        usuario.nombre(),
                        usuario.activado()
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> comprobarSesion(
            HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuario");

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                new UsuarioResponse(
                        usuario.id(),
                        usuario.username(),
                        usuario.email(),
                        usuario.nombre(),
                        usuario.activado()
                )
        );
    }

    // CERRAR SESIÓN

    @PostMapping("/logout")
    public ResponseEntity<MensajeResponse> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                new MensajeResponse("Sesión cerrada")
        );
    }

}