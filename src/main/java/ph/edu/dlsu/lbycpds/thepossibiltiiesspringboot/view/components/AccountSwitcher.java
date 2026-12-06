package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

// Handling: Uses SessionAccountManager.getAllSigned() and switchTo(). "Add another account" opens LoginView and keeps the current session account.
// Contains: Dropdown listing signed-in accounts, an "Add another account" option, and "Sign out".

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.RouteGuard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.util.List;


public class AccountSwitcher extends HorizontalLayout {

    public AccountSwitcher(SessionManager session, AuthService auth) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        User current = session.getActive().orElse(null);
        if (current == null) return;

        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);

        HorizontalLayout label = new HorizontalLayout(new Avatar(current.getFullName()), new Span(current.getFirstName()));
        label.setAlignItems(FlexComponent.Alignment.CENTER);
        MenuItem root = menu.addItem(label);
        SubMenu sub = root.getSubMenu();

        sub.addItem(current.getFullName() + " (" + current.getEmail() + ") - current").setEnabled(false);

        List<User> all = session.getAllSigned();
        for (User other : all) {
            if (other.getId().equals(current.getId())) continue;
            sub.addItem("Switch to " + other.getFullName() + " (" + other.getEmail() + ")", e -> {
                session.switchTo(other.getId());
                go(RouteGuard.homeRouteFor(other));
            });
        }

        sub.addComponent(new Hr()); // changed .add to .addComponent
        sub.addItem("Add another account", e -> go("login?add=true"));

        sub.addItem("Sign out", e -> {
            auth.logout();
            go(session.getActive().map(RouteGuard::homeRouteFor).orElse("login"));
        });

        if (all.size() > 1) {
            sub.addItem("Sign out of all accounts", e -> {
                auth.logoutAll();
                go("login");
            });
        }
        add(menu);
    }

    private void go(String route) {
        UI.getCurrent().getPage().setLocation(route);
    }
}
