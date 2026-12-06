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
// can still be copied from there when real email is not set up.
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    // the mail sender only exists if spring.mail.host is set
    private final ObjectProvider<JavaMailSender> mailSender;
    private final AppProperties props;

    // the "from" address is the mail username
    @Value("${spring.mail.username:no-reply@dlsud.edu.ph}")
    private String from;

    public EmailService(ObjectProvider<JavaMailSender> mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    public void send(String to, String subject, String body) {
        // always print a copy in the console first
        log.info("\n===== EMAIL (console copy) =====\nTo: {}\nSubject: {}\n{}\n================================", to, subject, body);

        // no mail sender set up, so the console copy is all we do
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
            // sending failed, but the console copy above still has the link
            log.warn("Could not send email to {}: {}", to, e.getMessage());
        }
    }

    // builds the reset email text and sends it
    public void sendPasswordReset(User user, String link) {
        String body = "Hi " + user.getFirstName() + ",\n\n"
                + "Use this link to reset your password. It works once and expires in "
                + props.getResetTokenMinutes() + " minutes:\n" + link
                + "\n\nIf you did not ask for this, ignore this email.";
        send(user.getEmail(), "The Possibilities - reset your password", body);
    }
}
