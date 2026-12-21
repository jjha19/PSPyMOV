
package com.dam2.examenpruebarest.domain.service;

import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoActivacion(String email, String codigo) {

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Activación de cuenta - Sistema");

            helper.setText("""
                    <html>
                    <body>
                        <h2>¡Bienvenido al sistema!</h2>
                        <p>Gracias por registrarte.</p>
                        <p>Tu código de activación es:</p>
                        <h2>%s</h2>
                        <p>Puedes activar tu cuenta desde este enlace:</p>
                        <a href="http://localhost:8080/auth/activar?codigo=%s">
                            Activar mi cuenta
                        </a>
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
