package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.GlobalErrorHandler;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

import java.util.Set;

// Route Guard
// ensures that users will only go to the routes/views that are available to their role
// Data Structures Used: Set

@Component
public class RouteGuard implements VaadinServiceInitListener {

    public static final String STUDENT_HOME = "home";
    public static final String ADMIN_HOME = "admin/dashboard";
    public static final String ADMIN_PREFIX = "admin";
    private static final Set<String> STUDENT_ONLY_PATHS =
            Set.of("", "browse", "my-collections", "recently-read", "submit");

    private static final Set<Class<?>> PUBLIC_VIEWS = Set.of(
            LoginView.class, StudentRegistrationView.class, AdminRegistrationView.class,
            ForgotPasswordView.class, ResetPasswordView.class);

    private final SessionManager session;

    public RouteGuard(SessionManager session) { this.session = session; }

    public static String homeRouteFor(User user) {
        return user.isAdmin() ? ADMIN_HOME : STUDENT_HOME;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(e -> e.getSession().setErrorHandler(new GlobalErrorHandler()));
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        boolean isPublic = PUBLIC_VIEWS.contains(target);
        User user = session.getActive().orElse(null);

        if (user == null) {
            if (!isPublic) event.forwardTo(LoginView.class);
            return;
        }

        if (isPublic) {
            if (target == LoginView.class) {
                boolean adding = event.getLocation().getQueryParameters().getParameters().containsKey("add");
                if (!adding) event.forwardTo(homeRouteFor(user));
            }
            return;
        }

        String path = event.getLocation().getPath();
        boolean adminPath = path.equals(ADMIN_PREFIX) || path.startsWith(ADMIN_PREFIX + "/");
        if (adminPath && !user.isAdmin()) {
            Notification.show("You don't have access to that page.");
            event.forwardTo(STUDENT_HOME);
        } else if (user.isAdmin() && STUDENT_ONLY_PATHS.contains(path)) {
            Notification.show("Admins use the admin pages.");
            event.forwardTo(ADMIN_HOME);
        }
    }
}