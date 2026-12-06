package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout;

// Handling: Gets the active user from SessionAccountManager. Logout calls AuthService.logout() and navigates to LoginView
// Contains: Student-facing AppLayout: logo, nav links (Home, Browse, Collections, Recently Read, Submit), SearchBar, AccountSwitcher, logout button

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

public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout(SessionManager session, AuthService auth) {
        H1 title = new H1("The Possibilities");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), title, new AccountSwitcher(session, auth));
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(title);
        header.getStyle().set("padding", "0 var(--lumo-space-m)");
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Home", ""));
        nav.addItem(new SideNavItem("Browse", "browse"));
        nav.addItem(new SideNavItem("My Collections", "my-collections"));
        nav.addItem(new SideNavItem("Recently Read", "recently-read"));
        nav.addItem(new SideNavItem("Submit Paper", "submit"));
        addToDrawer(nav);
    }
}

