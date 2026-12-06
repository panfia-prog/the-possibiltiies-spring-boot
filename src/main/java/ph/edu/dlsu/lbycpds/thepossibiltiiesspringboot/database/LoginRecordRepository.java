package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Used by: LoginRecordService
// Contains: List<LoginRecord> findTop50ByOrderByTimestampDesc(), List<LoginRecord> findByUser(User)

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Reads and saves login records in the database.
// // Saves and reads LoginRecords in the database. Spring builds the queries from the method names.
public interface LoginRecordRepository extends JpaRepository<LoginRecord, Long> {

    // Gets the 50 newest login records, ordered from latest to oldest
    List<LoginRecord> findTop50ByOrderByTimestampDesc();

    // Gets all login records for a specific user
    List<LoginRecord> findByUser(User user);
}