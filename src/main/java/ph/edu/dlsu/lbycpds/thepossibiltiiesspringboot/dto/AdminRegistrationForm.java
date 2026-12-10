package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto;

// Handling: adminCode is compared to AppProperties.adminRegistrationCode. A mismatch throws ValidationException
// Fields: Same fields as the student form, plus adminType, adminCode

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;

// getter and setter methods related to admin account registration

public class AdminRegistrationForm {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String confirmPassword;
    private Department department;
    private String idNumber;
    private AdminType adminType;
    private String registrationCode;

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

    public AdminType getAdminType() { return adminType; }
    public void setAdminType(AdminType v) { this.adminType = v; }
    public String getRegistrationCode() { return registrationCode; }
    public void setRegistrationCode(String v) { this.registrationCode = v; }
}
