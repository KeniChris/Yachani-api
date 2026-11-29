package com.yachaniapi.usuario.service;

import com.yachaniapi.usuario.exception.EnvioCorreoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;

    @Value("${MAIL_FROM:${spring.mail.username}}")
    private String correoRemitente;

    @Value("${app.contacto.destinatario:yachani.soporte@gmail.com}")
    private String destinatarioContacto;

    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** Envía la consulta al equipo; las respuestas se dirigen al correo del visitante. */
    public void enviarContacto(String nombre, String correo, String asunto, String texto) {
        String error = "No fue posible enviar tu mensaje. Inténtalo de nuevo más tarde.";
        if (correoRemitente == null || correoRemitente.isBlank()
                || destinatarioContacto == null || destinatarioContacto.isBlank()) {
            throw new EnvioCorreoException(error);
        }
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(correoRemitente);
            mensaje.setTo(destinatarioContacto);
            mensaje.setReplyTo(correo);
            mensaje.setSubject("[Contacto Yachani] " + asunto);
            mensaje.setText("Consulta recibida desde la página de Yachani.\n\n"
                    + "Nombre: " + nombre + "\n"
                    + "Correo: " + correo + "\n\n"
                    + texto);
            mailSender.send(mensaje);
        } catch (MailException exception) {
            throw new EnvioCorreoException(error);
        }
    }

    /**
     * Envía al usuario el código para recuperar su contraseña.
     */
    public void enviarCodigoRecuperacion(
            String correoDestino,
            String codigo) {

        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();

            mensaje.setFrom(correoRemitente);
            mensaje.setTo(correoDestino);
            mensaje.setSubject(
                    "Código para recuperar tu contraseña - Yachani"
            );
            mensaje.setText(
                    "Hola,\n\n"
                            + "Recibimos una solicitud para cambiar "
                            + "la contraseña de tu cuenta en Yachani.\n\n"
                            + "Tu código de recuperación es: "
                            + codigo
                            + "\n\nEste código será válido durante 10 minutos."
                            + "\n\nSi no solicitaste este cambio, "
                            + "puedes ignorar este mensaje."
                            + "\n\nEquipo Yachani"
            );

            mailSender.send(mensaje);

        } catch (MailException exception) {
            throw new EnvioCorreoException(
                    "No fue posible enviar el código de recuperación"
            );
        }
    }
    public void enviarNotificacion(String correoDestino, String titulo, String texto) {
        if (correoRemitente == null || correoRemitente.isBlank()) {
            throw new EnvioCorreoException("El remitente SMTP no está configurado.");
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(correoRemitente);
        mensaje.setTo(correoDestino);
        mensaje.setSubject("[Yachani] " + titulo);
        mensaje.setText("Hola,\n\n"
                + texto
                + "\n\nAbre Yachani y entra a Notificaciones para ver el detalle."
                + "\n\nEquipo Yachani");

        try {
            mailSender.send(mensaje);
        } catch (MailException exception) {
            throw new EnvioCorreoException("No fue posible enviar la notificación por SMTP.");
        }
    }
}
