package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout;

// Handling: Hide or disable links by adminType. For example, only a Librarian sees Archive.
// Contains: Admin AppLayout with links to Dashboard, Registrations, Login Records, Submissions, Archive.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.AccountSwitcher;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLayout;

import java.util.Optional;

public class AdminLayout extends AppLayout implements RouterLayout {

    public AdminLayout(SessionManager session, AuthService auth) {
        H1 title = new H1("The Possibilities - Admin");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), title, new AccountSwitcher(session, auth));
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(title);
        header.getStyle().set("padding", "0 var(--lumo-space-m)");
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", "admin/dashboard"));
        nav.addItem(new SideNavItem("Submissions", "admin/submissions"));
        Optional<Admin> admin = session.getActiveAdmin();
        if (admin.get().isLibrarian()) {
            nav.addItem(new SideNavItem("Archive", "admin/archive"));
        }
        if (auth.isLibrarian()) {
            nav.addItem(new SideNavItem("Registrations", "admin/registrations"));
            nav.addItem(new SideNavItem("Login Records", "admin/login-records"));
        }
        addToDrawer(nav);
    }
}
