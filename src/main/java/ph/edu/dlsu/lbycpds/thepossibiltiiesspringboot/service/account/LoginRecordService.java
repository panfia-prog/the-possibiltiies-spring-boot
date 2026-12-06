package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Read-only queries for the admin view.
// Contains: record, findRecent

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.LoginRecordRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

// Saves login attempts and reads them back for the admin page.
@Service
public class LoginRecordService {

    private final LoginRecordRepository repo;

    public LoginRecordService(LoginRecordRepository repo) { this.repo = repo; }

    // called by AuthService on every login attempt
    // user is null if the email has no account
    public void record(String email, User userOrNull, boolean success, String reason, String ip) {
        repo.save(new LoginRecord(email, userOrNull, success, reason, ip));
    }

    // the 50 newest attempts, newest first
    public List<LoginRecord> findRecent() { return repo.findTop50ByOrderByTimestampDesc(); }

    // all attempts of one user
    public List<LoginRecord> findByUser(User user) { return repo.findByUser(user); }
}

