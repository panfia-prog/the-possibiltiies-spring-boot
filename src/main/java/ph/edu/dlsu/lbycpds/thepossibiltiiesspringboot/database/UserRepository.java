package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// User Repository
// for storing and accessing user data

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByIdNumber(String idNumber);

    List<User> findAllByOrderByCreatedAtDesc();
}