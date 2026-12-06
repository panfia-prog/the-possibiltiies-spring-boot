package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.auth;

// Handling: Calls registerAdmin
// Contains: Fields for AdminRegistrationForm, an admin type selector and an admin code field.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.AdminRegistrationForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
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

// Admin sign up page. Same as the student page, plus the admin type
// and the admin registration code (the shared code from application.properties).
@Route("register-admin")
@PageTitle("Admin sign up | The Possibilities")
public class AdminRegistrationView extends VerticalLayout {

    public AdminRegistrationView(RegistrationService registration) {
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
        PasswordField code = new PasswordField("Admin registration code");
        PasswordField password = new PasswordField("Password (min 8 characters)");
        PasswordField confirm = new PasswordField("Confirm password");

        // connects each field to a field of AdminRegistrationForm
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

        // field names used by ValidationException -> the field to show the error on
        Map<String, HasValidation> fields = new LinkedHashMap<>();
        fields.put("firstName", first);
        fields.put("lastName", last);
        fields.put("email", email);
        fields.put("idNumber", idNumber);
        fields.put("department", department);
        fields.put("adminType", type);
        fields.put("registrationCode", code);
        fields.put("password", password);
        fields.put("confirmPassword", confirm);

        FormLayout form = new FormLayout(first, last, email, idNumber, department, type, code, password, confirm);
        form.setMaxWidth("640px");
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.setColspan(email, 2);

        Button submit = new Button("Create admin account", e -> {
            FormErrors.clear(fields);

            AdminRegistrationForm f = new AdminRegistrationForm();
            binder.writeBeanIfValid(f);
            try {
                registration.registerAdmin(f);
                Notification.show("Admin account created. You can log in now.");
                UI.getCurrent().navigate(LoginView.class);
            } catch (ValidationException ex) {
                FormErrors.show(ex, fields);
            }
        });
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new H2("Admin sign up"), form, submit, new RouterLink("Back to log in", LoginView.class));
    }
}

