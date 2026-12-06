package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

// Handling: Binds the form, calls RegistrationService.registerStudent, and shows ValidationException messages on the matching field.
// Contains: Fields for StudentRegistrationForm, with the department as a ComboBox.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.StudentRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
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
import com.vaadin.flow.component.shared.HasValidation;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.LinkedHashMap;
import java.util.Map;

// Student sign up page. The view only collects what the user typed;
// RegistrationService does the checking.
@Route("register")
@PageTitle("Student sign up | The Possibilities")
public class StudentRegistrationView extends VerticalLayout {

    public StudentRegistrationView(RegistrationService registration) {
        setAlignItems(FlexComponent.Alignment.CENTER);

        // the input fields
        TextField first = new TextField("First name");
        TextField last = new TextField("Last name");
        EmailField email = new EmailField("Email (@dlsud.edu.ph)");
        TextField idNumber = new TextField("ID number");
        ComboBox<Department> department = new ComboBox<>("SHS department");
        department.setItems(Department.values());
        department.setItemLabelGenerator(Department::getLabel);   // shows the nice name in the dropdown
        PasswordField password = new PasswordField("Password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm password");

        // the binder connects each field to a field of StudentRegistrationForm
        Binder<StudentRegistrationForm> binder = new Binder<>();
        binder.forField(first).bind(StudentRegistrationForm::getFirstName, StudentRegistrationForm::setFirstName);
        binder.forField(last).bind(StudentRegistrationForm::getLastName, StudentRegistrationForm::setLastName);
        binder.forField(email).bind(StudentRegistrationForm::getEmail, StudentRegistrationForm::setEmail);
        binder.forField(idNumber).bind(StudentRegistrationForm::getIdNumber, StudentRegistrationForm::setIdNumber);
        binder.forField(department).bind(StudentRegistrationForm::getDepartment, StudentRegistrationForm::setDepartment);
        binder.forField(password).bind(StudentRegistrationForm::getPassword, StudentRegistrationForm::setPassword);
        binder.forField(confirm).bind(StudentRegistrationForm::getConfirmPassword, StudentRegistrationForm::setConfirmPassword);

        // field names used by ValidationException -> the field to show the error on
        Map<String, HasValidation> fields = new LinkedHashMap<>();
        fields.put("firstName", first);
        fields.put("lastName", last);
        fields.put("email", email);
        fields.put("idNumber", idNumber);
        fields.put("department", department);
        fields.put("password", password);
        fields.put("confirmPassword", confirm);

        FormLayout form = new FormLayout(first, last, email, idNumber, department, password, confirm);
        form.setMaxWidth("640px");
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.setColspan(email, 2);

        Button submit = new Button("Create account", e -> {
            clearErrors(fields);

            // copy what was typed into a form object, then send it to the service
            StudentRegistrationForm f = new StudentRegistrationForm();
            binder.writeBeanIfValid(f);
            try {
                registration.registerStudent(f);
                Notification.show("Account created. You can log in now.");
                UI.getCurrent().navigate(LoginView.class);
            } catch (ValidationException ex) {
                showError(ex, fields);   // error appears under the matching field
            }
        });
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new H2("Student sign up"), form, submit,
                new RouterLink("Already have an account? Log in", LoginView.class));
    }

    // removes the red error marks from all the fields
    private void clearErrors(Map<String, HasValidation> fields) {
        fields.values().forEach(f -> f.setInvalid(false));
    }

    // the exception carries a field name (like "email"). We find that field and show the message there.
    // If there is no field name, we just show a notification.
    private void showError(ValidationException ex, Map<String, HasValidation> fields) {
        HasValidation target = ex.getField() == null ? null : fields.get(ex.getField());
        if (target == null) {
            Notification.show(ex.getMessage());
        } else {
            target.setErrorMessage(ex.getMessage());
            target.setInvalid(true);
        }
    }
}

