package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Read-only queries for the admin view.
// Contains: record, findRecent

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.LoginRecordRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginRecordService {

    private final LoginRecordRepository repo;

    public LoginRecordService(LoginRecordRepository repo) { this.repo = repo; }

    // called by AuthService on every login attempt
    public void record(String email, User userOrNull, boolean success, String reason, String ip) {
        repo.save(new LoginRecord(email, userOrNull, success, reason, ip));
    }

    public List<LoginRecord> findRecent() { return repo.findTop50ByOrderByTimestampDesc(); }

    public List<LoginRecord> findByUser(User user) { return repo.findByUser(user); }
}

