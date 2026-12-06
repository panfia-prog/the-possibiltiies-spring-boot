package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

// Handling: Calls UserRepository through a service method. Member 1 owns this view.
// Contains: Grid of all accounts with name, email, role, department, date.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.RouteGuard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.RegistrationService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.List;

// Admin page that lists every account (students and admins) in a table, with a search box.
// Only librarians can open it.
@Route(value = "admin/registrations", layout = AdminLayout.class)
@PageTitle("Registrations | The Possibilities")
public class RegistrationsView extends VerticalLayout implements BeforeEnterObserver {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AuthService auth;

    public RegistrationsView(RegistrationService registration, AuthService auth) {
        this.auth = auth;
        setSizeFull();

        // get all the accounts once
        List<User> all = registration.findAllAccounts();

        // the table and its columns
        Grid<User> grid = new Grid<>(User.class, false);
        grid.addColumn(User::getFullName).setHeader("Name").setSortable(true);
        grid.addColumn(User::getEmail).setHeader("Email").setSortable(true);
        grid.addColumn(User::getRole).setHeader("Role").setSortable(true);
        // details = ID number / department, plus the admin type if the account is an admin
        grid.addColumn(u -> u.getIdNumber() + " / " + u.getDepartment()
                + (u instanceof Admin a ? " / " + a.getAdminType().getLabel() : "")).setHeader("Details");
        grid.addColumn(u -> u.getCreatedAt().format(FMT)).setHeader("Registered");
        grid.setItems(all);

        // search box: keeps only the accounts whose name or email contains the typed text
        TextField filter = new TextField();
        filter.setPlaceholder("Search name or email...");
        filter.setClearButtonVisible(true);
        filter.setValueChangeMode(ValueChangeMode.LAZY);
        filter.addValueChangeListener(e -> {
            String q = e.getValue().trim().toLowerCase();
            grid.setItems(all.stream().filter(u ->
                    u.getFullName().toLowerCase().contains(q) || u.getEmail().contains(q)).toList());
        });

        add(new H2("Registrations"), filter, grid);
    }

    // runs before the page opens: anyone who is not a librarian is sent back to the dashboard
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!auth.isLibrarian()) {
            Notification.show("Only librarians can view registrations.");
            event.forwardTo(RouteGuard.ADMIN_HOME);
        }
    }
}
