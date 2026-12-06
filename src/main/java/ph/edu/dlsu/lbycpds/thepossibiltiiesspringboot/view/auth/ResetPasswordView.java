package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

// Handling: Calls resetPassword. On success, redirect to login.
// Contains: Route like reset/:token, with a new password and confirmation.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.PasswordResetService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.HasValidation;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.Map;

// The page opened from the emailed link, like /reset/abc123.
// The last part of the address is the token (the secret code).
// If the token is good we show the new password form, if not we show a message.
@Route("reset")
@PageTitle("Reset password | The Possibilities")
public class ResetPasswordView extends VerticalLayout implements HasUrlParameter<String> {

    private final PasswordResetService resets;

    public ResetPasswordView(PasswordResetService resets) {
        this.resets = resets;
        setAlignItems(FlexComponent.Alignment.CENTER);
    }

    // Vaadin calls this with the token from the address
    @Override
    public void setParameter(BeforeEvent event, String token) {
        removeAll();
        add(new H2("Reset password"));

        // bad, used or expired link
        if (!resets.isTokenValid(token)) {
            add(new Div("This reset link is invalid or has expired."),
                    new RouterLink("Request a new link", ForgotPasswordView.class));
            return;
        }

        PasswordField password = new PasswordField("New password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm new password");
        password.setWidth("320px");
        confirm.setWidth("320px");
        Map<String, HasValidation> fields = Map.of("password", password, "confirmPassword", confirm);

        Button save = new Button("Reset password", e -> {
            FormErrors.clear(fields);
            try {
                resets.resetPassword(token, password.getValue(), confirm.getValue());
                Notification.show("Password updated. Please log in.");
                UI.getCurrent().navigate(LoginView.class);
            } catch (ValidationException ex) {
                FormErrors.show(ex, fields);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(password, confirm, save);
    }
}
