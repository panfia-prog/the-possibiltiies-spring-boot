package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout;

// Handling: Gets the active user from SessionAccountManager. Logout calls AuthService.logout() and navigates to LoginView
// Contains: Student-facing AppLayout: logo, nav links (Home, Browse, Collections, Recently Read, Submit), SearchBar, AccountSwitcher, logout button

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.AccountSwitcher;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLayout;

/**
 * Frame around every student page.
 * Top bar = menu button + site title + account switcher.
 * Left drawer = the menu links (Home, Browse, ...).
 * A view uses it by writing layout = MainLayout.class in its @Route.
 */
public class MainLayout extends AppLayout implements RouterLayout {

    public MainLayout(SessionManager session, AuthService auth) {
        // Green theme: Vaadin reads these settings, so buttons, focus outlines
        // and the selected menu item turn green without styling each one.
        getStyle()
                .set("--lumo-primary-color", Theme.GREEN)
                .set("--lumo-primary-text-color", Theme.GREEN)
                .set("--lumo-primary-color-50pct", "rgba(46, 125, 50, 0.5)")
                .set("--lumo-primary-color-10pct", "rgba(46, 125, 50, 0.1)")
                .set("background-color", Theme.WHITE);

        // Site title in the top bar
        H1 title = new H1("The Possibilities");
        title.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0")
                .set("color", Theme.DARK_GREEN);

        // Top bar: menu toggle, title, account switcher (title takes the free space)
        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), title, new AccountSwitcher(session, auth));
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(title);
        header.getStyle()
                .set("padding", "0 var(--lumo-space-m)")
                .set("border-bottom", "3px solid " + Theme.GREEN);
        addToNavbar(header);

        // Left menu. The second word is the page's route (the @Route value of that view).
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Home", "home"));
        nav.addItem(new SideNavItem("Browse", "browse"));
        nav.addItem(new SideNavItem("My Collections", "my-collections"));
        nav.addItem(new SideNavItem("Recently Read", "recently-read"));
        nav.addItem(new SideNavItem("Submit Paper", "submit"));
        addToDrawer(nav);
    }
}