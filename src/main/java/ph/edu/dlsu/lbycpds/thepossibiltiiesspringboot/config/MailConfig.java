package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

// Tells Spring to scan this class for @Bean methods on startup
@Configuration
// Creates a sender for the forget password
public class MailConfig {

    // This helps take note that JavaMailSender that is built upon MailConfig is for EmailService
    @Bean
    // Only creates this bean if 'spring.mail.host' is defined in application.properties
    @ConditionalOnProperty(name = "spring.mail.host")
    // Builds the mail sender using settings from application.properties (or default values after ':')
    public JavaMailSender javaMailSender(@Value("${spring.mail.host}") String host,
                                         // Injects the SMTP port, defaulting to 587 (standard) if not specified
                                         @Value("${spring.mail.port:587}") int port,
                                         // Injects the sender email username that defaults to an empty string if omitted
                                         @Value("${spring.mail.username:}") String username,
                                         // Injects the Gmail app password, defaulting to an empty string if omitted
                                         @Value("${spring.mail.password:}") String password) {
        // This creates a blank sender in preparation for the forget password
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        // Takes the information above to the blank sender
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);
        Properties p = sender.getJavaMailProperties();

        // Sets the sender's settings so the mail server will accept it
        // Send mail using SMTP
        p.put("mail.transport.protocol", "smtp");
        // Log in with the username and password before sending
        p.put("mail.smtp.auth", "true");
        // Encrypt the connection so the email and password can't be read on the way
        p.put("mail.smtp.starttls.enable", "true");
        // Give the finished mail sender to Spring
        return sender;
    }
}
