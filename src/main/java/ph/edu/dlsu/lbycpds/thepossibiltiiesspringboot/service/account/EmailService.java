package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Spring Mail. For the demo, also print the reset link to the console so it works without SMTP.
// Contains: send(to, subject, body)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.AppProperties;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Sends emails. Every email is also printed in the console, so the reset link
// can still be copied from there
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final AppProperties props;

    @Value("${spring.mail.username:no-reply@dlsud.edu.ph}")
    private String from;

    public EmailService(ObjectProvider<JavaMailSender> mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    public void send(String to, String subject, String body) {
        log.info("\n===== EMAIL (console copy) =====\nTo: {}\nSubject: {}\n{}\n================================", to, subject, body);

        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) return;

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            sender.send(msg);
        } catch (MailException e) {
            log.warn("Could not send email to {}: {}", to, e.getMessage());
        }
    }

    public void sendPasswordReset(User user, String link) {
        String body = "Hi " + user.getFirstName() + ",\n\n"
                + "Use this link to reset your password. It works once and expires in "
                + props.getResetTokenMinutes() + " minutes:\n" + link
                + "\n\nIf you did not ask for this, ignore this email.";
        send(user.getEmail(), "The Possibilities - reset your password", body);
    }
}
