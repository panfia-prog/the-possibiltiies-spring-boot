package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Used by: PasswordResetService
// Contains: Optional<PasswordResetToken> findByToken(String), void deleteByExpiresAtBefore(LocalDateTime)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PasswordResetToken;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);
    void deleteByExpiresAtBefore(LocalDateTime time);

    List<PasswordResetToken> findByUserAndUsedFalse(User user);
}