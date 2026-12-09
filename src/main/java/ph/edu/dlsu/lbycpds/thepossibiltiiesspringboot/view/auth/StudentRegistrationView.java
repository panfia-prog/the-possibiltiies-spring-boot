package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.StudentRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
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

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

@Route("register")
@PageTitle("Student sign up | The Possibilities")
public class StudentRegistrationView extends VerticalLayout {

    public StudentRegistrationView(RegistrationService registration, AuthService auth) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        TextField first = new TextField("First name");
        TextField last = new TextField("Last name");
        EmailField email = new EmailField("Email (@dlsud.edu.ph)");
        TextField idNumber = new TextField("ID number");
        ComboBox<Department> department = new ComboBox<>("SHS department");
        // students can pick any strand except Librarian
        department.setItems(Arrays.stream(Department.values()).filter(d -> d != Department.LIBRARIAN).toList());
        department.setItemLabelGenerator(Department::getLabel);   // shows the nice name in the dropdown
        PasswordField password = new PasswordField("Password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm password");

        Binder<StudentRegistrationForm> binder = new Binder<>();
        binder.forField(first).bind(StudentRegistrationForm::getFirstName, StudentRegistrationForm::setFirstName);
        binder.forField(last).bind(StudentRegistrationForm::getLastName, StudentRegistrationForm::setLastName);
        binder.forField(email).bind(StudentRegistrationForm::getEmail, StudentRegistrationForm::setEmail);
        binder.forField(idNumber).bind(StudentRegistrationForm::getIdNumber, StudentRegistrationForm::setIdNumber);
        binder.forField(department).bind(StudentRegistrationForm::getDepartment, StudentRegistrationForm::setDepartment);
        binder.forField(password).bind(StudentRegistrationForm::getPassword, StudentRegistrationForm::setPassword);
        binder.forField(confirm).bind(StudentRegistrationForm::getConfirmPassword, StudentRegistrationForm::setConfirmPassword);

        // field name (used by ValidationException) -> what to do to show the error on that field
        Map<String, Consumer<String>> errors = new LinkedHashMap<>();
        errors.put("firstName", msg -> { first.setErrorMessage(msg); first.setInvalid(true); });
        errors.put("lastName", msg -> { last.setErrorMessage(msg); last.setInvalid(true); });
        errors.put("email", msg -> { email.setErrorMessage(msg); email.setInvalid(true); });
        errors.put("idNumber", msg -> { idNumber.setErrorMessage(msg); idNumber.setInvalid(true); });
        errors.put("department", msg -> { department.setErrorMessage(msg); department.setInvalid(true); });
        errors.put("password", msg -> { password.setErrorMessage(msg); password.setInvalid(true); });
        errors.put("confirmPassword", msg -> { confirm.setErrorMessage(msg); confirm.setInvalid(true); });

        Runnable clearErrors = () -> {
            first.setInvalid(false);
            last.setInvalid(false);
            email.setInvalid(false);
            idNumber.setInvalid(false);
            department.setInvalid(false);
            password.setInvalid(false);
            confirm.setInvalid(false);
        };

        FormLayout form = new FormLayout(first, last, email, idNumber, department, password, confirm);
        form.setMaxWidth("640px");
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.setColspan(email, 2);

        Button submit = new Button("Create account", e -> {
            clearErrors.run();

            StudentRegistrationForm f = new StudentRegistrationForm();
            binder.writeBeanIfValid(f);
            try {
                registration.registerStudent(f);
                Notification.show("Account created. You can log in now.");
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

        add(new H2("Student sign up"), form, submit,
                new RouterLink("Already have an account? Log in", LoginView.class));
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