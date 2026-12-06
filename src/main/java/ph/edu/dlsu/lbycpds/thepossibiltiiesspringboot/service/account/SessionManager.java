package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account;

// Keeps a list of signed-in accounts in the VaadinSession and one active account. This is the Google-style account switcher.
// Contains: addAccount, switchTo, getActive, getAllSigned, remove

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.AccessDeniedException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Remembers who is logged in on this browser. Several accounts can be logged in at once
// (like switching accounts on Google) but only one is active.
// @VaadinSessionScope means each browser session gets its own copy.
@Component
@VaadinSessionScope
public class SessionManager {

    private final UserRepository users;

    // ids of all the accounts that are logged in
    private final List<Long> accountIds = new ArrayList<>();

    // id of the account being used right now
    private Long activeId;

    public SessionManager(UserRepository users) { this.users = users; }

    // adds the account to the list and makes it the active one
    public void addAccount(User user) {
        if (!accountIds.contains(user.getId())) accountIds.add(user.getId());
        activeId = user.getId();
    }

    // switches to an account that is already logged in (no password needed)
    public void switchTo(Long userId) {
        if (!accountIds.contains(userId)) {
            throw new AccessDeniedException("That account is not signed in on this browser.");
        }
        activeId = userId;
    }

    // the active account. We load it from the database each time, so a disabled account is dropped right away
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

    // every logged-in account, in the order they were added
    public List<User> getAllSigned() {
        List<User> result = new ArrayList<>();
        for (Long id : new ArrayList<>(accountIds)) users.findById(id).ifPresent(result::add);
        return result;
    }

    // logs out one account. If it was the active one, the last account still in the list
    // becomes the active one (or nobody if the list is empty)
    public void remove(Long userId) {
        accountIds.remove(userId);
        if (userId.equals(activeId)) {
            activeId = accountIds.isEmpty() ? null : accountIds.get(accountIds.size() - 1);
        }
    }

    // logs out everyone
    public void removeAll() {
        accountIds.clear();
        activeId = null;
    }

    public boolean isLoggedIn() { return getActive().isPresent(); }
}