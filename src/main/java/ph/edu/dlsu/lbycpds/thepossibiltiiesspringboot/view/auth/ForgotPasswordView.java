package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

// Handling: Calls requestReset and always shows "If the email exists, a link was sent."
// Contains: Email field and a send button.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.PasswordResetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

// Forgot password page: the user types their email and we send a reset link.
// The message is always the same, so nobody can tell whether an email has an account.
@Route("forgot-password")
@PageTitle("Forgot password | The Possibilities")
public class ForgotPasswordView extends VerticalLayout {

    public ForgotPasswordView(PasswordResetService resets) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        EmailField email = new EmailField("Email");
        email.setWidth("320px");

        Button send = new Button("Send reset link", e -> {
            resets.requestReset(email.getValue());
            Notification.show("If the email exists, a link was sent.");
        });
        send.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new H2("Forgot password"), email, send, new RouterLink("Back to log in", LoginView.class));
    }
}

