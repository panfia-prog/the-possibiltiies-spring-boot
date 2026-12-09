package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.PasswordResetService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

// The page opened from the emailed link, like /reset/abc123.
// The last part of the address is the token (the secret code).
// If the token is good we show the new password form, if not we show a message.
@Route("reset")
@PageTitle("Reset password | The Possibilities")
public class ResetPasswordView extends VerticalLayout implements HasUrlParameter<String> {

    private final PasswordResetService resets;
    private final AuthService auth;

    public ResetPasswordView(PasswordResetService resets, AuthService auth) {
        this.resets = resets;
        this.auth = auth;
        setAlignItems(FlexComponent.Alignment.CENTER);
    }

    @Override
    public void setParameter(BeforeEvent event, String token) {
        removeAll();
        add(new H2("Reset password"));

        if (!resets.isTokenValid(token)) {
            add(new Div("This reset link is invalid or has expired."),
                    new RouterLink("Request a new link", ForgotPasswordView.class));
            return;
        }

        PasswordField password = new PasswordField("New password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm new password");
        password.setWidth("320px");
        confirm.setWidth("320px");
        Map<String, Consumer<String>> errors = new LinkedHashMap<>();
        errors.put("password", msg -> { password.setErrorMessage(msg); password.setInvalid(true); });
        errors.put("confirmPassword", msg -> { confirm.setErrorMessage(msg); confirm.setInvalid(true); });

        Runnable clearErrors = () -> {
            password.setInvalid(false);
            confirm.setInvalid(false);
        };

        Button save = new Button("Reset password", e -> {
            clearErrors.run();
            try {
                resets.resetPassword(token, password.getValue(), confirm.getValue());
                Notification.show("Password updated. Please log in.");
                if (auth.isLoggedIn()) {
                    UI.getCurrent().getPage().setLocation("login?add=true");
                } else {
                    UI.getCurrent().navigate(LoginView.class);
                }
            } catch (ValidationException ex) {
                showError(ex, errors);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(password, confirm, save);
    }

    private void showError(ValidationException ex, Map<String, Consumer<String>> errors) {
        Consumer<String> target = ex.getField() == null ? null : errors.get(ex.getField());
        if (target == null) {
            Notification.show(ex.getMessage());
        } else {
            target.accept(ex.getMessage());
        }
    }
}