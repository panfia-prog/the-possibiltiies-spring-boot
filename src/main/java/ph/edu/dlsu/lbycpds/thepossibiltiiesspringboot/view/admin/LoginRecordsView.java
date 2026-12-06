package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

// Handling: Calls LoginRecordService.findRecent. Member 1 owns this view.
// Contains: Grid of recent logins with time and success or failure.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.RouteGuard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.LoginRecord;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.LoginRecordService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;

// Admin page that shows the latest login attempts (successful and failed).
// Only librarians can open it.
@Route(value = "admin/login-records", layout = AdminLayout.class)
@PageTitle("Login Records | The Possibilities")
public class LoginRecordsView extends VerticalLayout implements BeforeEnterObserver {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AuthService auth;
    private final LoginRecordService records;
    private final Grid<LoginRecord> grid = new Grid<>(LoginRecord.class, false);
    private final Checkbox failedOnly = new Checkbox("Failed attempts only");

    public LoginRecordsView(LoginRecordService records, AuthService auth) {
        this.records = records;
        this.auth = auth;
        setSizeFull();

        // the table columns
        grid.addColumn(r -> r.getTimestamp().format(FMT)).setHeader("Time");
        grid.addColumn(LoginRecord::getEmail).setHeader("Email");
        grid.addColumn(r -> r.isSuccess() ? "Success" : "Failed").setHeader("Result");
        grid.addColumn(r -> r.getFailureReason() == null ? "" : r.getFailureReason()).setHeader("Reason");
        grid.addColumn(r -> r.getIpAddress() == null ? "" : r.getIpAddress()).setHeader("IP address");

        // refresh button and the "failed only" checkbox both reload the table
        Button refresh = new Button("Refresh", e -> reload());
        failedOnly.addValueChangeListener(e -> reload());

        add(new H2("Login Records"), new HorizontalLayout(failedOnly, refresh), grid);
        reload();
    }

    // loads the latest records, and drops the successful ones if "failed only" is ticked
    private void reload() {
        grid.setItems(records.findRecent().stream()
                .filter(r -> !failedOnly.getValue() || !r.isSuccess())
                .toList());
    }

    // runs before the page opens: anyone who is not a librarian is sent back to the dashboard
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!auth.isLibrarian()) {
            Notification.show("Only librarians can view login records.");
            event.forwardTo(RouteGuard.ADMIN_HOME);
        }
    }
}