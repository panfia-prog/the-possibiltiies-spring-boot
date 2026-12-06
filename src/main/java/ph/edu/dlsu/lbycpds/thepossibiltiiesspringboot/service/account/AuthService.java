package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Verify against the hash, write a LoginRecord, set the session user.
// Contains: login(email, password), logout()

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.AccessDeniedException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util.EmailValidator;
import com.vaadin.flow.server.VaadinRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

// Handles logging in and out. It also has the role checks that the other services and views use
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final LoginRecordService records;
    private final SessionManager session;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       LoginRecordService records, SessionManager session) {
        this.users = users;
        this.encoder = encoder;
        this.records = records;
        this.session = session;
    }

    // How it works:
    // 1. check the email
    // 2. find the user
    // 3. compare the password with the saved hash
    // 4. check the account is enabled
    // save a login record and add the user to the session
    // note: every attempt (passed or failed) gets a LoginRecord.
    public User login(String rawEmail, String rawPassword) {
        String email = EmailValidator.normalize(rawEmail);
        String ip = currentIp();

        if (email.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("Please enter your email and password.");
        }

        // only @dlsu.edu.ph emails are allowed to log in
        if (!EmailValidator.isDlsudEmail(email)) {
            records.record(email, null, false, "Wrong email domain", ip);
            throw new ValidationException("Only " + EmailValidator.DLSUD_DOMAIN + " accounts can log in.");
        }

        User user = users.findByEmail(email).orElse(null);

        // same message for "no such email" and "wrong password" so nobody can guess which emails exist
        if (user == null || !encoder.matches(rawPassword, user.getPasswordHash())) {
            records.record(email, user, false, user == null ? "Unknown email" : "Wrong password", ip);
            throw new ValidationException("Invalid email or password.");
        }
        if (!user.isEnabled()) {
            records.record(email, user, false, "Account disabled", ip);
            throw new ValidationException("This account is disabled. Please contact the library.");
        }

        records.record(email, user, true, null, ip);
        session.addAccount(user);
        return user;
    }

    // logs out the account that is currently active
    public void logout() {
        session.getActive().ifPresent(u -> session.remove(u.getId()));
    }

    // logs out every account on this browser
    public void logoutAll() { session.removeAll(); }

    // who is logged in
    public Optional<User> currentUser() { return session.getActive(); }
    public Optional<Student> currentStudent() { return session.getActiveStudent(); }
    public Optional<Admin> currentAdmin() { return session.getActiveAdmin(); }

    //  yes/no checks, used by views to show or hide things
    public boolean isLoggedIn() { return session.isLoggedIn(); }
    public boolean isStudent() { return currentStudent().isPresent(); }
    public boolean isAdmin() { return currentAdmin().isPresent(); }
    public boolean isLibrarian() { return currentAdmin().map(Admin::isLibrarian).orElse(false); }
    public boolean isProfessorAdviser() { return currentAdmin().map(Admin::isProfessorAdviser).orElse(false); }

    //they throw AccessDeniedException if the role is wrong
    public User requireLogin() {
        return currentUser().orElseThrow(() -> new AccessDeniedException("Please log in first."));
    }

    public Student requireStudent() {
        return currentStudent().orElseThrow(() -> new AccessDeniedException("Only students can do this."));
    }

    public Admin requireAdmin() {
        return currentAdmin().orElseThrow(() -> new AccessDeniedException("Only admins can do this."));
    }

    public Admin requireLibrarian() {
        Admin a = requireAdmin();
        if (!a.isLibrarian()) throw new AccessDeniedException("Only librarians can do this.");
        return a;
    }

    public Admin requireProfessorAdviser() {
        Admin a = requireAdmin();
        if (!a.isProfessorAdviser()) throw new AccessDeniedException("Only professors/advisers can do this.");
        return a;
    }

    // gets the IP address of whoever sent the current request (null if there is no request)
    private String currentIp() {
        VaadinRequest req = VaadinRequest.getCurrent();
        return req == null ? null : req.getRemoteAddr();
    }
}

