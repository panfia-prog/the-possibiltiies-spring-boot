package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.AdminRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.AuthService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.RegistrationService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

// Admin sign up page. Same as the student page, plus the admin type
// and the admin registration code (the shared code from application.properties).
@Route("register-admin")
@PageTitle("Admin sign up | The Possibilities")
public class AdminRegistrationView extends VerticalLayout {

    public AdminRegistrationView(RegistrationService registration, AuthService auth) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        // the input fields
        TextField first = new TextField("First name");
        TextField last = new TextField("Last name");
        EmailField email = new EmailField("Email (@dlsud.edu.ph)");
        TextField idNumber = new TextField("ID number");
        ComboBox<Department> department = new ComboBox<>("SHS department");
        department.setItems(Department.values());
        department.setItemLabelGenerator(Department::getLabel);
        ComboBox<AdminType> type = new ComboBox<>("Admin type");
        type.setItems(AdminType.values());
        type.setItemLabelGenerator(AdminType::getLabel);

        type.addValueChangeListener(e -> {
            if (e.getValue() == AdminType.LIBRARIAN) department.setValue(Department.LIBRARIAN);
        });
        PasswordField code = new PasswordField("Admin registration code");
        PasswordField password = new PasswordField("Password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm password");

        Binder<AdminRegistrationForm> binder = new Binder<>();
        binder.forField(first).bind(AdminRegistrationForm::getFirstName, AdminRegistrationForm::setFirstName);
        binder.forField(last).bind(AdminRegistrationForm::getLastName, AdminRegistrationForm::setLastName);
        binder.forField(email).bind(AdminRegistrationForm::getEmail, AdminRegistrationForm::setEmail);
        binder.forField(idNumber).bind(AdminRegistrationForm::getIdNumber, AdminRegistrationForm::setIdNumber);
        binder.forField(department).bind(AdminRegistrationForm::getDepartment, AdminRegistrationForm::setDepartment);
        binder.forField(type).bind(AdminRegistrationForm::getAdminType, AdminRegistrationForm::setAdminType);
        binder.forField(code).bind(AdminRegistrationForm::getRegistrationCode, AdminRegistrationForm::setRegistrationCode);
        binder.forField(password).bind(AdminRegistrationForm::getPassword, AdminRegistrationForm::setPassword);
        binder.forField(confirm).bind(AdminRegistrationForm::getConfirmPassword, AdminRegistrationForm::setConfirmPassword);

        Map<String, Consumer<String>> errors = new LinkedHashMap<>();
        errors.put("firstName", msg -> { first.setErrorMessage(msg); first.setInvalid(true); });
        errors.put("lastName", msg -> { last.setErrorMessage(msg); last.setInvalid(true); });
        errors.put("email", msg -> { email.setErrorMessage(msg); email.setInvalid(true); });
        errors.put("idNumber", msg -> { idNumber.setErrorMessage(msg); idNumber.setInvalid(true); });
        errors.put("department", msg -> { department.setErrorMessage(msg); department.setInvalid(true); });
        errors.put("adminType", msg -> { type.setErrorMessage(msg); type.setInvalid(true); });
        errors.put("registrationCode", msg -> { code.setErrorMessage(msg); code.setInvalid(true); });
        errors.put("password", msg -> { password.setErrorMessage(msg); password.setInvalid(true); });
        errors.put("confirmPassword", msg -> { confirm.setErrorMessage(msg); confirm.setInvalid(true); });

        Runnable clearErrors = () -> {
            first.setInvalid(false);
            last.setInvalid(false);
            email.setInvalid(false);
            idNumber.setInvalid(false);
            department.setInvalid(false);
            type.setInvalid(false);
            code.setInvalid(false);
            password.setInvalid(false);
            confirm.setInvalid(false);
        };

        FormLayout form = new FormLayout(first, last, email, idNumber, department, type, code, password, confirm);
        form.setMaxWidth("640px");
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.setColspan(email, 2);

        Button submit = new Button("Create admin account", e -> {
            clearErrors.run();

            AdminRegistrationForm f = new AdminRegistrationForm();
            binder.writeBeanIfValid(f);
            try {
                registration.registerAdmin(f);
                Notification.show("Admin account created. You can log in now.");
                if (auth.isLoggedIn()) {
                    UI.getCurrent().getPage().setLocation("login?add=true");
                } else {
                    UI.getCurrent().navigate(LoginView.class);
                }
            } catch (ValidationException ex) {
                showError(ex, errors);
            }
        });
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new H2("Admin sign up"), form, submit, new RouterLink("Back to log in", LoginView.class));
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