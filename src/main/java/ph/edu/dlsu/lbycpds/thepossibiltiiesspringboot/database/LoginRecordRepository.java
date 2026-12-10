package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;

import java.util.List;

// Login Record Repository
// for storing and accessing logins

public interface LoginRecordRepository extends JpaRepository<LoginRecord, Long> {

    // Fetch the 50 most recent login logs
    List<LoginRecord> findTop50ByOrderByTimestampDesc();

    List<LoginRecord> findByUser(User user);
}