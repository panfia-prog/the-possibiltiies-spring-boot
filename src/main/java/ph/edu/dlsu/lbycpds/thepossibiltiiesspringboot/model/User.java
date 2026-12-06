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

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Department department;

    @Column(nullable = false, unique = true)
    private String idNumber;

    @Column(nullable = false)
    private boolean enabled = true;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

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
