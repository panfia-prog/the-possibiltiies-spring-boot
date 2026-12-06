package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Written on every login attempt. Admins read it.
// contains: user, timestamp, success

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "login_records")
public class LoginRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    private User user;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(nullable = false)
    private boolean success;

    private String failureReason;

    private String ipAddress;

    public LoginRecord(String email, User user, boolean success, String failureReason, String ipAddress) {
        this.email = email;
        this.user = user;
        this.success = success;
        this.failureReason = failureReason;
        this.ipAddress = ipAddress;
    }
}