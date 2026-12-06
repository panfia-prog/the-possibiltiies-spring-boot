package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto;

// Handling: @NotBlank on each text field, minimum password length, department required. The email domain and password match are checked in RegistrationService.
// Fields: firstName, lastName, email, password, confirmPassword, department, idNumber

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;

public class StudentRegistrationForm {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String confirmPassword;
    private Department department;
    private String idNumber;

    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { this.firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { this.lastName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String v) { this.confirmPassword = v; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department v) { this.department = v; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String v) { this.idNumber = v; }
}