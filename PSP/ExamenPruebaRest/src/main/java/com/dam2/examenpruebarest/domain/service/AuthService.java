package com.dam2.examenpruebarest.domain.service;

import com.dam2.examenpruebarest.data.modelo.UserEntity;
import com.dam2.examenpruebarest.data.UserRepository;
import com.dam2.examenpruebarest.domain.modelo.Usuario;
import com.dam2.examenpruebarest.ui.dto.login.RegistroRequest;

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

    // PASO 1: IDENTIFICAR USUARIO

    public void iniciarLogin(String username, HttpSession session) {

        UserEntity usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario no encontrado"
                ));

        session.removeAttribute("usuario");
        session.removeAttribute("loginPendiente");
        session.removeAttribute("loginValidado");

        session.setAttribute("loginPendiente", usuario.getUsername());
    }

    // PASO 2: COMPROBAR CONTRASEÑA

    public void comprobarPassword(String password, HttpSession session) {

        String username = (String) session.getAttribute("loginPendiente");

        if (username == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Primero debes iniciar el login"
            );
        }

        session.removeAttribute("loginPendiente");

        UserEntity usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario no encontrado"
                ));

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Contraseña incorrecta"
            );
        }

        if (!usuario.isActivado()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no está activada"
            );
        }

        session.setAttribute("loginValidado", convertir(usuario));
    }

    // PASO 3: FINALIZAR LOGIN

    public Usuario finalizarLogin(HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("loginValidado");

        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Primero debes comprobar la contraseña"
            );
        }

        session.removeAttribute("loginValidado");
        session.setAttribute("usuario", usuario);

        return usuario;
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