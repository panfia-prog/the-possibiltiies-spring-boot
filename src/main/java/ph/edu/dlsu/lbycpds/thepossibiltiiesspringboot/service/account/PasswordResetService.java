package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Create a token and send the link through EmailService. Give the same response whether or not the email exists.
// Contains: requestReset(email), resetPassword(token, newPassword)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.AppProperties;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PasswordResetTokenRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PasswordResetToken;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util.EmailValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

// Forgot password / reset password.
// The code in the emailed link is random. We only save a SHA-256 copy of it,
// so even someone who reads the database cannot use the links.
@Service
public class PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final EmailService emailService;
    private final AppProperties props;

    public PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens,
                                PasswordEncoder encoder, EmailService emailService, AppProperties props) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
        this.emailService = emailService;
        this.props = props;
    }

    // Step 1: the user asks for a reset link.
    @Transactional
    public void requestReset(String rawEmail) {
        // clean up tokens that already expired
        tokens.deleteByExpiresAtBefore(LocalDateTime.now());

        // if the email has no account we just stop, so the screen looks the same either way
        Optional<User> found = users.findByEmail(EmailValidator.normalize(rawEmail));
        if (found.isEmpty()) return;
        User user = found.get();

        // cancel the older unused links, only the newest one should work
        tokens.findByUserAndUsedFalse(user).forEach(t -> t.setUsed(true));

        // make a random code and save its scrambled copy with an expiry time
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new PasswordResetToken(sha256(code), user,
                LocalDateTime.now().plusMinutes(props.getResetTokenMinutes())));

        // email the link that contains the real code
        emailService.sendPasswordReset(user, props.getBaseUrl() + "/reset/" + code);
    }

    // used by ResetPasswordView to decide whether to show the form
    public boolean isTokenValid(String code) { return findValid(code).isPresent(); }

    // short version, when the view already checked the confirmation
    public void resetPassword(String code, String newPassword) {
        resetPassword(code, newPassword, newPassword);
    }

    // Step 2: the user opens the link and types a new password.
    @Transactional
    public void resetPassword(String code, String newPassword, String confirm) {
        PasswordResetToken token = findValid(code)
                .orElseThrow(() -> new ValidationException("This reset link is invalid or has expired."));
        RegistrationService.validatePassword(newPassword, confirm);

        User user = token.getUser();
        user.setPasswordHash(encoder.encode(newPassword));   // save the new password as a hash
        users.save(user);

        token.setUsed(true);                                  // the link cannot be used again
        tokens.save(token);
    }

    // finds the token for this code, but only if it is not used and not expired
    private Optional<PasswordResetToken> findValid(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        return tokens.findByToken(sha256(code)).filter(PasswordResetToken::isValid);
    }

    // turns text into a fixed hash
    private static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
