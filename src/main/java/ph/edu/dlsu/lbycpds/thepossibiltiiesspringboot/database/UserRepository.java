package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Saves and searches User rows in the database (using Long IDs) without manual SQL
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by their email address (returns Optional in case no account matches)
    Optional<User> findByEmail(String email);

    // Checks if an account with this email already exists (returns true or false)
    boolean existsByEmail(String email);

    // Checks if an account with this school ID number already exists (returns true or false)
    boolean existsByIdNumber(String idNumber);

    // Gets all users, ordered from newest registered to oldest
    List<User> findAllByOrderByCreatedAtDesc();
}