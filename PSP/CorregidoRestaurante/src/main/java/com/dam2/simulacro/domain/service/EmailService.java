package com.dam2.simulacro.domain.service;

import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * [DADO] Envía el correo de activación a MailHog (localhost:1025).
 * Los correos se ven en http://localhost:8025
 *
 * Solo ENVÍA. Generar el código, guardarlo en el usuario y comprobarlo
 * después es parte del examen.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoActivacion(String email, String codigo) {

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Activa tu cuenta - Restaurantes");
            helper.setText("""
                    <html>
                    <body>
                        <h2>Bienvenido/a</h2>
                        <p>Tu código de activación es:</p>
                        <h2>%s</h2>
                        <p>O pulsa aquí:
                           <a href="http://localhost:8080/api/auth/activar?codigo=%s">Activar mi cuenta</a>
                        </p>
                    </body>
                    </html>
                    """.formatted(codigo, codigo), true);

            mailSender.send(mensaje);
            log.info("Correo de activación enviado a {}", email);

        } catch (Exception e) {
            log.error("Error al enviar correo a {}", email, e);
        }
    }
}
