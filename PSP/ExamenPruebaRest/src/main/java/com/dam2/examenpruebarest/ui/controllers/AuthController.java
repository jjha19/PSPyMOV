package com.dam2.examenpruebarest.ui.controllers;

import com.dam2.examenpruebarest.domain.modelo.Usuario;
import com.dam2.examenpruebarest.domain.service.AuthService;

import com.dam2.examenpruebarest.ui.dto.login.*;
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

    // REGISTRO

    @PostMapping("/register")
    public ResponseEntity<MensajeResponse> registrar(
            @RequestBody RegistroRequest request) {

        authService.registrar(request);

        return ResponseEntity.ok(
                new MensajeResponse("Registro correcto. Revisa tu correo para activar la cuenta")
        );
    }

    // PASO 1: IDENTIFICAR USUARIO

    @PostMapping("/login/iniciar")
    public ResponseEntity<MensajeResponse> iniciarLogin(
            @RequestBody IniciarLoginRequest request,
            HttpSession session) {

        authService.iniciarLogin(request.username(), session);

        return ResponseEntity.ok(
                new MensajeResponse("Usuario identificado")
        );
    }

    // PASO 2: COMPROBAR CONTRASEÑA

    @PostMapping("/login/comprobar")
    public ResponseEntity<MensajeResponse> comprobarPassword(
            @RequestBody ConfirmarLoginRequest request,
            HttpSession session) {

        authService.comprobarPassword(request.password(), session);

        return ResponseEntity.ok(
                new MensajeResponse("Contraseña correcta")
        );
    }

    // PASO 3: FINALIZAR LOGIN

    @PostMapping("/login/finalizar")
    public ResponseEntity<UsuarioResponse> finalizarLogin(
            HttpServletRequest request,
            HttpSession session) {

        Usuario usuario = authService.finalizarLogin(session);

        request.changeSessionId();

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

    // COMPROBAR SESIÓN

    @GetMapping("/session")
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