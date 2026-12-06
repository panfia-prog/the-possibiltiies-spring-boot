package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Shared fields live here. Never store a plain password; hash it with BCrypt.
// Must contain: id, firstName, lastName, email (unique), passwordHash, department, idNumber, createdAt, enabled

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User's first name (required)
    @Column(nullable = false)
    private String firstName;

    // User's last name (required)
    @Column(nullable = false)
    private String lastName;

    // User's lowercase @dlsu.edu.ph email (required and must be unique)
    @Column(nullable = false, unique = true)
    private String email;

    // BCrypt password hash
    @Column(nullable = false)
    private String passwordHash;

    // Saves the SHS department enum as readable text
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Department department;

    // User's school ID number (required and must be unique)
    @Column(nullable = false, unique = true)
    private String idNumber;

    // Tracks if the account is active
    // false = banned from logging in
    @Column(nullable = false)
    private boolean enabled = true;

    // Locks createdAt so it can't be edited later
    @Setter(AccessLevel.NONE)
    // Date and time when the account was created (locked after saving)
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructor called by Student and Admin when creating a new account
    protected User(String firstName, String lastName, String email, String passwordHash,
                   String idNumber, Department department) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.idNumber = idNumber;
        this.department = department;
    }

    public abstract String getRole();

    public boolean isAdmin() { return false; }
    public boolean isStudent() { return false; }

    // To display names in UI
    public String getFullName() { return firstName + " " + lastName; }
}
