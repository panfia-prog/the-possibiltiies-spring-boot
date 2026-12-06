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

// Registers this class as a Spring bean so Vaadin automatically hooks it up at startup
@Component
// Implements VaadinServiceInitListener so we can attach navigation checks to every user session
public class RouteGuard implements VaadinServiceInitListener {

    //Defines fixed URL paths and lists the pages anyone can visit without logging in.
    // The default landing URL ("") for logged-in students
    public static final String STUDENT_HOME = "";
    // The default landing URL ("admin/dashboard") for logged-in admins
    public static final String ADMIN_HOME = "admin/dashboard";
    // The URL prefix ("admin") that marks any page restricted to admins only
    public static final String ADMIN_PREFIX = "admin";
    // The URL ("submit") that only students are allowed to access (admins cannot submit papers)
    public static final String STUDENT_ONLY_ROUTE = "submit";

    // The pages of all the logged-out visitors can see or open
    private static final Set<Class<?>> PUBLIC_VIEWS = Set.of(
            LoginView.class, StudentRegistrationView.class, AdminRegistrationView.class,
            ForgotPasswordView.class, ResetPasswordView.class);

    // Connects SessionManager to check the active user and provides a home-route helper.
    // To look up who is currently logged in
    private final SessionManager session;

    // Spring automatically passes in the active SessionManager bean
    public RouteGuard(SessionManager session) { this.session = session; }

    // Returns "admin/dashboard" if the user is an admin, or "" (default) if they are a student
    public static String homeRouteFor(User user) {
        return user.isAdmin() ? ADMIN_HOME : STUDENT_HOME;
    }

    // Attaches the error handler and the pre-navigation security check to every browser tab.
    // Runs once when Vaadin initializes the web application
    @Override
    public void serviceInit(ServiceInitEvent event) {
        // Listens for every new browser session and attaches GlobalErrorHandler to catch unhandled errors
        event.getSource().addSessionInitListener(e -> e.getSession().setErrorHandler(new GlobalErrorHandler()));
        // Listens for every new browser tab/UI and attaches our beforeEnter() guard before any page loads
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    // Intercepts every page navigation before it renders and redirects users based on login state and role.
    // Runs automatically right before any Vaadin view is displayed to the user
    private void beforeEnter(BeforeEnterEvent event) {
        // Gets the Java class of the page the user is trying to open like AdminDashboardView.class
        Class<?> target = event.getNavigationTarget();
        // checks whether the page requires you to be logged in or not
        boolean isPublic = PUBLIC_VIEWS.contains(target);
        // Fetches the currently logged-in User from the session, or null if nobody is logged in
        User user = session.getActive().orElse(null);

        // CASE 1: Nobody is logged in
        if (user == null) {
            // If they are trying to visit a protected page, redirect them to the Login page
            if (!isPublic) event.forwardTo(LoginView.class);
            return;
        }

        // CASE 2: User is already logged in, but is trying to open a login/register/reset page
        if (isPublic) {
            // Checks if they intentionally opened LoginView to add a second account
            boolean adding = target == LoginView.class
                    && event.getLocation().getQueryParameters().getParameters().containsKey("add");
            // Unless they are adding another account, redirect them from login/register back to their home page
            if (!adding) event.forwardTo(homeRouteFor(user));
            // Stop running further checks
            return;
        }

        // CASE 3: User is logged in and visiting a protected page
        // Gets the URL path the user navigated to
        String path = event.getLocation().getPath();
        // Checks if the URL is "admin" or starts with "admin/"
        boolean adminPath = path.equals(ADMIN_PREFIX) || path.startsWith(ADMIN_PREFIX + "/");
        // If a non-admin (student) tries to open an admin URL:
        if (adminPath && !user.isAdmin()) {
            // show an access-denied pop-up message
            Notification.show("You don't have access to that page.");
            // and redirect them back to the student home page
            event.forwardTo(STUDENT_HOME);
            // Otherwise, if an admin tries to open the student-only "submit" page:
        } else if (path.equals(STUDENT_ONLY_ROUTE) && user.isAdmin()) {
            // show a pop-up explaining admins cannot submit papers
            Notification.show("Admins cannot submit papers.");
            // and redirect them back to the admin dashboard
            event.forwardTo(ADMIN_HOME);
        }
    }
}