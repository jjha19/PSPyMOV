package com.dam2.simulacro.domain.service;

import com.dam2.simulacro.data.UserRepository;
import com.dam2.simulacro.data.modelo.UserEntity;
import com.dam2.simulacro.domain.modelo.Usuario;
import com.dam2.simulacro.ui.dto.login.RegistroRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // REGISTRO

    public void registrar(RegistroRequest request) {

        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()
                || request.email() == null || request.email().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes completar los campos obligatorios"
            );
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario ya existe"
            );
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        String codigo = UUID.randomUUID().toString();

        UserEntity usuario = new UserEntity();

        usuario.setUsername(request.username());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setEmail(request.email());
        usuario.setNombre(request.nombre());
        usuario.setCodigoActivacion(codigo);
        usuario.setActivado(false);

        userRepository.save(usuario);

        emailService.enviarCorreoActivacion(
                usuario.getEmail(),
                codigo
        );
    }

    // ACTIVACIÓN DE CUENTA

    public void activar(String codigo) {

        UserEntity usuario = userRepository.findByCodigoActivacion(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Código de activación no válido"
                ));

        usuario.setActivado(true);
        usuario.setCodigoActivacion(null);

        userRepository.save(usuario);
    }

    public Usuario login(String username, String password, HttpSession session) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes indicar usuario y contraseña"
            );
        }

        // CORREGIDO: aquí había removeAttribute("loginPendiente"/"loginValidado"),
        // restos del login en 3 pasos. Con un solo paso no hacen falta.

        UserEntity usuario = userRepository.findByUsername(username).orElse(null);
        if (usuario == null || !passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario o contraseña incorrectos"
            );
        }

        if (!usuario.isActivado()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no está activada"
            );
        }

        Usuario usuarioLogueado = convertir(usuario);
        session.setAttribute("usuario", usuarioLogueado);

        return usuarioLogueado;
    }

    // CONVERTIR ENTITY A MODELO DE DOMINIO

    private Usuario convertir(UserEntity usuario) {

        return new Usuario(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.isActivado()
        );
    }
}