package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Single use, expires in about 30 minutes.
// contains: token, user, expiresAt, used

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Creates all getter methods automatically (getId, getToken, getUser, getExpiresAt, isUsed)
@Getter
// Creates the empty constructor JPA needs
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// Marks this class as a database table
@Entity
// Names the database table "password_reset_tokens"
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    // Primary key ID that auto-increments
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The secret reset code sent in the user's email link (required and must be unique)
    @Column(nullable = false, unique = true)
    private String token;

    // Links to the User who requested the password reset (required)
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private User user;

    // Exact date and time when this reset link stops working
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // Creates setUsed() so we can mark the token as spent after the password is changed
    @Setter
    // Tracks whether the link has already been used (starts as false)
    @Column(nullable = false)
    private boolean used = false;

    // Constructor used when generating a new password reset token to save
    public PasswordResetToken(String token, User user, LocalDateTime expiresAt) {
        this.token = token;
        this.user = user;
        this.expiresAt = expiresAt;
    }

    // Returns true if the current time has passed the expiration time
    public boolean isExpired() { return LocalDateTime.now().isAfter(expiresAt); }
    // Returns true if the token hasn't been used yet and hasn't expired
    public boolean isValid() { return !used && !isExpired(); }
}