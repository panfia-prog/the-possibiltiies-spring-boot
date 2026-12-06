package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Used by: PasswordResetService
// Contains: Optional<PasswordResetToken> findByToken(String), void deleteByExpiresAtBefore(LocalDateTime)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PasswordResetToken;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Saves and finds password reset tokens in the database.
// Spring builds the queries from the method names, so we write no SQL.
// <PasswordResetToken, Long> stores PasswordResetToken objects and their id is a Long.

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // Finds the one token that matches the given value.
    // Optional means "may be empty", for example when the link was typed wrong.
    // The value we search with is the hashed version of the code in the email link.
    Optional<PasswordResetToken> findByToken(String token);

    // Deletes every token whose expiry time is before the given time.
    // We pass the current time, so this cleans out all the expired tokens.
    // Must be called from a @Transactional method, because it changes the database.
    void deleteByExpiresAtBefore(LocalDateTime time);

    // Finds all of this user's tokens that have not been used yet.
    // When a user asks for a new link, we mark these as used so only the newest link works.
    List<PasswordResetToken> findByUserAndUsedFalse(User user);
}