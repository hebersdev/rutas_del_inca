package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.email.from:heberthsed@gmail.com}")
    private String fromEmail;

    public void enviarCodigoPasswordless(String email, String codigo) {
        logger.info("Iniciando envio de email a: {}", email);
        
        try {
            enviarEmailHtml(email, codigo);
            logger.info("Email HTML enviado exitosamente a: {}", email);
            
        } catch (MessagingException e) {
            logger.warn("Error en email HTML, intentando email simple: {}", e.getMessage());
            
            try {
                enviarEmailSimple(email, codigo);
                logger.info("Email simple enviado exitosamente a: {}", email);
            } catch (Exception ex) {
                logger.error("Error critico enviando email: {}", ex.getMessage());
                throw new RuntimeException("No se pudo enviar el email: " + ex.getMessage());
            }
        }
    }

    private void enviarEmailHtml(String email, String codigo) throws MessagingException {
        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(email);
        helper.setSubject("Tu codigo de acceso - Rutas del Inca");

        String logoUrl = "https://i.postimg.cc/FH58RydS/logo-Rutas-Del-Inca.png";
        String htmlContent = crearTemplateEmail(codigo, logoUrl);
        helper.setText(htmlContent, true);

        mailSender.send(mensaje);
    }

    private String crearTemplateEmail(String codigo, String logoUrl) {
        return """
                <!DOCTYPE html>
                <html lang='es'>
                <head>
                    <meta charset='UTF-8'>
                    <meta name='viewport' content='width=device-width, initial-scale=1.0'>
                    <title>Codigo de Verificacion - Rutas del Inca</title>
                    <style>
                        body {
                            margin: 0;
                            padding: 0;
                            background-color: #f9f9f9;
                            font-family: Arial, Helvetica, sans-serif;
                        }
                        .email-container {
                            max-width: 560px;
                            margin: 40px auto;
                            background-color: #fff;
                            border-radius: 12px;
                            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
                            padding: 40px 35px;
                            border: 1px solid #e0e0e0;
                        }
                        .logo {
                            display: block;
                            margin: 0 auto 25px auto;
                            width: 120px;
                            height: auto;
                        }
                        .logo-footer {
                            display: block;
                            width: 120px;
                        }
                        h1 {
                            font-size: 24px;
                            color: #1A2B49;
                            font-weight: 900;
                            margin-bottom: 18px;
                            text-align: left;
                            letter-spacing: 0.5px;
                        }
                        p {
                            font-size: 15px;
                            color: #444;
                            text-align: left;
                            margin-bottom: 25px;
                        }
                        .code {
                            display: block;
                            font-size: 36px;
                            font-weight: 900;
                            text-align: left;
                            color: #FA7E31;
                            margin-bottom: 15px;
                            letter-spacing: 3px;
                            font-family: 'Trebuchet MS', Arial, sans-serif;
                        }
                        hr {
                            margin: 35px 0;
                            border: none;
                            border-top: 1px solid #e0e0e0;
                        }
                        .footer {
                            font-size: 13px;
                            color: #555;
                            text-align: left;
                        }
                    </style>
                </head>
                <body>
                    <div class='email-container'>
                        <img src='%s' alt='Logo Rutas del Inca' class='logo'/>
                        <h1>Tu codigo de verificacion de Rutas del Inca</h1>
                        <p>No compartas tu codigo con nadie; el equipo de Rutas del Inca nunca te lo pedira.</p>
                        <span class='code'>%s</span>
                        <p>Este codigo expira en 10 minutos.</p>
                        <hr>
                        <div class='footer'>
                            <img src='%s' alt='Logo Rutas del Inca' class='logo-footer'/>
                            Rutas del Inca<br>
                            Av. Jose Pardo, Miraflores, Lima, Peru<br>
                            © 2025 Rutas del Inca - Todos los derechos reservados
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(logoUrl, codigo, logoUrl);
    }

    private void enviarEmailSimple(String email, String codigo) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(fromEmail);
        mensaje.setTo(email);
        mensaje.setSubject("Tu codigo de acceso - Rutas del Inca");
        mensaje.setText("""
                Hola,

                Tu codigo de acceso es: %s

                Este codigo expira en 10 minutos.

                Si no solicitaste este codigo, ignora este mensaje.

                Saludos,
                Equipo Rutas del Inca
                """.formatted(codigo));
        mailSender.send(mensaje);
    }
}