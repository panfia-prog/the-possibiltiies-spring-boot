package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Keeps a list of signed-in accounts in the VaadinSession and one active account. This is the Google-style account switcher.
// Contains: addAccount, switchTo, getActive, getAllSigned, remove

import org.springframework.context.annotation.Scope;            // Added
import org.springframework.context.annotation.ScopedProxyMode;  // Added
import org.springframework.stereotype.Component;                // Added
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.AccessDeniedException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
//import com.vaadin.flow.spring.annotation.VaadinSessionScope;
//import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
//@VaadinSessionScope
/*
Both store data per browser session, but the change gives Spring
a placeholder at startup so your app doesn't crash before the first user visits.
 */
@Scope(value = "vaadin-session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class SessionManager {

    private final UserRepository users;

    private final List<Long> accountIds = new ArrayList<>();

    private Long activeId;

    public SessionManager(UserRepository users) { this.users = users; }

    public void addAccount(User user) {
        if (!accountIds.contains(user.getId())) accountIds.add(user.getId());
        activeId = user.getId();
    }

    public void switchTo(Long userId) {
        if (!accountIds.contains(userId)) {
            throw new AccessDeniedException("That account is not signed in on this browser.");
        }
        activeId = userId;
    }

    public Optional<User> getActive() {
        if (activeId == null) return Optional.empty();
        Optional<User> u = users.findById(activeId).filter(User::isEnabled);
        if (u.isEmpty()) remove(activeId);
        return u;
    }

    public Optional<Student> getActiveStudent() {
        return getActive().filter(User::isStudent).map(Student.class::cast);
    }

    public Optional<Admin> getActiveAdmin() {
        return getActive().filter(User::isAdmin).map(Admin.class::cast);
    }

    public List<User> getAllSigned() {
        List<User> result = new ArrayList<>();
        for (Long id : new ArrayList<>(accountIds)) users.findById(id).ifPresent(result::add);
        return result;
    }

    public void remove(Long userId) {
        accountIds.remove(userId);
        if (userId.equals(activeId)) {
            activeId = accountIds.isEmpty() ? null : accountIds.get(accountIds.size() - 1);
        }
    }

    public void removeAll() {
        accountIds.clear();
        activeId = null;
    }

    public boolean isLoggedIn() { return getActive().isPresent(); }
}