package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.GlobalErrorHandler;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.User;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.AdminRegistrationView;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.ForgotPasswordView;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.LoginView;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.ResetPasswordView;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth.StudentRegistrationView;

import java.util.Arrays;
import java.util.List;

@Component
public class RouteGuard implements VaadinServiceInitListener {

    public static final String STUDENT_HOME = "";
    public static final String ADMIN_HOME = "admin/dashboard";
    public static final String ADMIN_PREFIX = "admin";
    public static final String STUDENT_ONLY_ROUTE = "submit";

    private static final List<Class<?>> PUBLIC_VIEWS = Arrays.asList(
            LoginView.class,
            StudentRegistrationView.class,
            AdminRegistrationView.class,
            ForgotPasswordView.class,
            ResetPasswordView.class
    );

    private final SessionManager sessionManager;

    public RouteGuard(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public static String homeRouteFor(User user) {
        if (user.isAdmin()) {
            return ADMIN_HOME;
        }
        return STUDENT_HOME;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(sessionEvent -> {
            sessionEvent.getSession().setErrorHandler(new GlobalErrorHandler());
        });

        event.getSource().addUIInitListener(uiEvent -> {
            uiEvent.getUI().addBeforeEnterListener(this::checkRouteAccess);
        });
    }

    private void checkRouteAccess(BeforeEnterEvent event) {
        Class<?> targetView = event.getNavigationTarget();
        boolean isPublicView = PUBLIC_VIEWS.contains(targetView);
        User currentUser = sessionManager.getActive().orElse(null);

        if (currentUser == null) {
            if (!isPublicView) {
                event.forwardTo(LoginView.class);
            }
            return;
        }

        if (isPublicView) {
            // Allow logged-in users to reach LoginView only when adding another account
            boolean isAddingAccount = targetView == LoginView.class
                    && event.getLocation().getQueryParameters().getParameters().containsKey("add");

            if (!isAddingAccount) {
                event.forwardTo(homeRouteFor(currentUser));
            }
            return;
        }

        String path = event.getLocation().getPath();
        boolean isAdminRoute = path.equals(ADMIN_PREFIX) || path.startsWith(ADMIN_PREFIX + "/");

        if (isAdminRoute && !currentUser.isAdmin()) {
            Notification.show("You don't have access to that page.");
            event.forwardTo(STUDENT_HOME);
        } else if (path.equals(STUDENT_ONLY_ROUTE) && currentUser.isAdmin()) {
            Notification.show("Admins cannot submit papers.");
            event.forwardTo(ADMIN_HOME);
        }
    }
}