package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

// Handling: Calls AuthService.login. On success it redirects a student to HomeView and an admin to DashboardView.
// Contains: Email, password, login button, links to register and forgot password.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config.RouteGuard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.BrowseView;

// The login page, used by both students and admins.
// After a successful login a student goes to the home page and an admin goes to the dashboard.
@Route("login")
@PageTitle("Log in | The Possibilities")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final H2 title = new H2("Log in");

    public LoginView(AuthService auth) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        EmailField email = new EmailField("Email");
        email.setWidth("320px");
        PasswordField password = new PasswordField("Password");
        password.setWidth("320px");

        Button login = new Button("Log in", e -> {
            try {
                User u = auth.login(email.getValue(), password.getValue());
                // reload the page at the user's home so the menus are built for the new user
                UI.getCurrent().getPage().setLocation(RouteGuard.homeRouteFor(u));
            } catch (ValidationException ex) {
                Notification.show(ex.getMessage());
                password.clear();
            }
        });
        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        login.setWidth("320px");
        login.addClickShortcut(Key.ENTER);   // pressing Enter also logs in

        HorizontalLayout links = new HorizontalLayout(
                new RouterLink("Student sign up", StudentRegistrationView.class),
                new RouterLink("Admin sign up", AdminRegistrationView.class),
                new RouterLink("Forgot password?", ForgotPasswordView.class));

        add(title, email, password, login, links);
    }

    // runs before the page shows: changes the title when adding another account
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("add")) {
            title.setText("Add another account");
        }
    }
}
