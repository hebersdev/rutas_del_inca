package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Value("${resend.api.key}")
    private String resendApiKey;

    @Value("${app.email.from:heberthsed@gmail.com}")
    private String fromEmail;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void enviarCodigoPasswordless(String email, String codigo) {
        logger.info("Enviando email con Resend a: {}", email);
        
        try {
            String logoUrl = "https://i.postimg.cc/FH58RydS/logo-Rutas-Del-Inca.png";
            String htmlContent = crearTemplateEmail(codigo, logoUrl);
            
            enviarEmailResend(email, "Tu codigo de acceso - Rutas del Inca", htmlContent);
            logger.info("Email enviado exitosamente a: {}", email);
            
        } catch (Exception e) {
            logger.error("Error enviando email: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo enviar el email: " + e.getMessage());
        }
    }

    private void enviarEmailResend(String to, String subject, String html) {
        try {
            String url = "https://api.resend.com/emails";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(resendApiKey);
            
            ObjectNode emailData = objectMapper.createObjectNode();
            emailData.put("from", fromEmail);
            
            ArrayNode toArray = objectMapper.createArrayNode();
            toArray.add(to);
            emailData.set("to", toArray);
            
            emailData.put("subject", subject);
            emailData.put("html", html);
            
            HttpEntity<String> request = new HttpEntity<>(emailData.toString(), headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Resend API error: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            logger.error("Error en Resend API: {}", e.getMessage());
            throw new RuntimeException("Error enviando email via Resend: " + e.getMessage(), e);
        }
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
}