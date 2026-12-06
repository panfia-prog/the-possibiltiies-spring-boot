package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Written on every login attempt. Admins read it.
// contains: user, timestamp, success

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;


// One row for EVERY login attempt, success or failure.
// Admins read these in LoginRecordsView.
// user is NULL when the typed email has no account
// Creates all getter methods automatically
@Getter
// Creates the empty constructor JPA needs
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// Marks this class as a database table
@Entity
// Names the database table "login_records"
@Table(name = "login_records")
public class LoginRecord {

    // Primary key ID that auto-increments
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to the User who tried logging in (null if the email doesn't exist)
    @ManyToOne(fetch = FetchType.EAGER)
    private User user;

    // The email address typed into the login form
    @Column(nullable = false)
    private String email;

    // Exact date and time of the login attempt
    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    // True if login worked, false if it failed
    @Column(nullable = false)
    private boolean success;

    // Why the login failed
    private String failureReason;

    // IP address of the device used to log in
    private String ipAddress;

    // Constructor used when creating a new login record to save
    public LoginRecord(String email, User user, boolean success, String failureReason, String ipAddress) {
        this.email = email;
        this.user = user;
        this.success = success;
        this.failureReason = failureReason;
        this.ipAddress = ipAddress;
    }
}