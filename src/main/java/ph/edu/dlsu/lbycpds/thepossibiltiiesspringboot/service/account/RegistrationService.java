package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Check the email is unique, the password matches its confirmation, and the domain is right. Hash the password, then save.
// Contains: registerStudent(form), registerAdmin(form)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.AppProperties;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.AdminRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.StudentRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util.EmailValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

// Creates student and admin accounts. All the checks are done here (not in the views),
// and each error says which field it is about so the form can show it under that field.
@Service
public class RegistrationService {

    public static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AppProperties props;

    public RegistrationService(UserRepository users, PasswordEncoder encoder, AppProperties props) {
        this.users = users;
        this.encoder = encoder;
        this.props = props;
    }

    // check the fields, hash the password, save the student
    @Transactional
    public Student registerStudent(StudentRegistrationForm f) {
        String email = validateCommon(f.getFirstName(), f.getLastName(), f.getEmail(), f.getDepartment(),
                f.getIdNumber(), f.getPassword(), f.getConfirmPassword());

        Student s = new Student(f.getFirstName().trim(), f.getLastName().trim(), email,
                encoder.encode(f.getPassword()), f.getIdNumber().trim(), f.getDepartment());
        return users.save(s);
    }

    // same as the student one, plus the admin type and the admin registration code
    @Transactional
    public Admin registerAdmin(AdminRegistrationForm f) {
        String email = validateCommon(f.getFirstName(), f.getLastName(), f.getEmail(), f.getDepartment(),
                f.getIdNumber(), f.getPassword(), f.getConfirmPassword());

        if (f.getAdminType() == null) throw new ValidationException("adminType", "Please choose Librarian or Professor/Adviser.");
        if (!codeMatches(f.getRegistrationCode())) throw new ValidationException("registrationCode", "Invalid admin registration code.");

        Admin a = new Admin(f.getFirstName().trim(), f.getLastName().trim(), email,
                encoder.encode(f.getPassword()), f.getIdNumber().trim(), f.getDepartment(), f.getAdminType());
        return users.save(a);
    }

    // all accounts, newest first (for the Registrations page)
    public List<User> findAllAccounts() { return users.findAllByOrderByCreatedAtDesc(); }

    // password rules, also used when resetting a password
    public static void validatePassword(String password, String confirm) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new ValidationException("password", "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        if (!password.equals(confirm)) throw new ValidationException("confirmPassword", "Passwords do not match.");
    }

    // checks the fields that students and admins both fill in, and returns the cleaned-up email
    private String validateCommon(String firstName, String lastName, String rawEmail, Department department,
                                  String rawIdNumber, String password, String confirmPassword) {
        if (isBlank(firstName)) throw new ValidationException("firstName", "First name is required.");
        if (isBlank(lastName)) throw new ValidationException("lastName", "Last name is required.");

        String email = EmailValidator.normalize(rawEmail);
        if (!EmailValidator.isValidFormat(email)) throw new ValidationException("email", "Please enter a valid email address.");
        if (!EmailValidator.isDlsudEmail(email)) throw new ValidationException("email", "Only @dlsud.edu.ph email addresses are allowed.");
        if (users.existsByEmail(email)) throw new ValidationException("email", "An account with that email already exists.");

        if (department == null) throw new ValidationException("department", "Please choose your SHS department.");
        String id = rawIdNumber == null ? "" : rawIdNumber.trim();
        if (id.isEmpty()) throw new ValidationException("idNumber", "ID number is required.");
        if (!id.matches("[A-Za-z0-9-]{4,20}")) throw new ValidationException("idNumber", "ID number may only contain letters, digits and dashes.");
        if (users.existsByIdNumber(id)) throw new ValidationException("idNumber", "That ID number is already registered.");

        validatePassword(password, confirmPassword);
        return email;
    }

    // compares the typed admin code with the real one from application.properties
    private boolean codeMatches(String given) {
        if (given == null) return false;
        byte[] a = given.trim().getBytes(StandardCharsets.UTF_8);
        byte[] b = props.getAdminRegistrationCode().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
