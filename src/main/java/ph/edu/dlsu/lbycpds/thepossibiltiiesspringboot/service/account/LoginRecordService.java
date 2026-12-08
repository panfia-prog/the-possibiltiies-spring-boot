package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

import jakarta.annotation.PostConstruct;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.LoginRecordRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util.LinkedStack;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class LoginRecordService {

    private static final int MAX_RECENT = 50;

    private final LoginRecordRepository repo;

    private final LinkedStack<LoginRecord> recent = new LinkedStack<>();

    public LoginRecordService(LoginRecordRepository repo) { this.repo = repo; }

    // runs once when the app starts: fills the stack with the latest attempts already in the database
    @PostConstruct
    void loadRecent() {
        List<LoginRecord> newestFirst = repo.findTop50ByOrderByTimestampDesc();
        // push the oldest first, so the newest ends up on top
        for (int i = newestFirst.size() - 1; i >= 0; i--) {
            recent.push(newestFirst.get(i));
        }
    }

    // called by AuthService on every login attempt; user is null if the email has no account.
    // synchronized because many users can log in at the same time and they share this one service.
    public synchronized void record(String email, User userOrNull, boolean success, String reason, String ip) {
        // save in the database first, then put the saved record on top of the stack
        LoginRecord saved = repo.save(new LoginRecord(email, userOrNull, success, reason, ip));
        recent.push(saved);
        trimToLimit();
    }

    // the recent attempts, newest first (read from the stack)
    public synchronized List<LoginRecord> findRecent() {
        List<LoginRecord> result = new ArrayList<>();
        LinkedStack<LoginRecord> temp = new LinkedStack<>();

        // pop everything: we get newest first, and keep a copy in temp (in reverse order)
        while (!recent.isEmpty()) {
            LoginRecord r = recent.pop();
            result.add(r);
            temp.push(r);
        }
        // put them back so the stack is not empty afterwards
        while (!temp.isEmpty()) {
            recent.push(temp.pop());
        }
        return result;
    }

    public synchronized void pushRecent(LoginRecord record) {
        recent.push(record);
        trimToLimit();
    }

    // pop: removes the newest attempt from the stack and returns it (empty if the stack is empty).
    public synchronized Optional<LoginRecord> popRecent() {
        return recent.isEmpty() ? Optional.empty() : Optional.of(recent.pop());
    }

    // peek: looks at the newest attempt without removing it (empty if the stack is empty)
    public synchronized Optional<LoginRecord> peekRecent() {
        return recent.isEmpty() ? Optional.empty() : Optional.of(recent.peek());
    }

    public synchronized boolean isRecentEmpty() {
        return recent.isEmpty();
    }

    public synchronized int recentSize() {
        return recent.size();
    }

    public synchronized void clearRecent() {
        recent.clear();
    }

    public synchronized void reloadRecent() {
        recent.clear();
        loadRecent();
    }

    public List<LoginRecord> findByUser(User user) { return repo.findByUser(user); }

    private void trimToLimit() {
        if (recent.size() <= MAX_RECENT) return;

        LinkedStack<LoginRecord> temp = new LinkedStack<>();
        while (recent.size() > 1) {
            temp.push(recent.pop());
        }
        recent.pop();   // this is the oldest attempt
        while (!temp.isEmpty()) {
            recent.push(temp.pop());
        }
    }
}