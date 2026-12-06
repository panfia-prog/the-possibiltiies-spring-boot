package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Created only through Admin registration
// Contains: AdminType adminType

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class Admin extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminType adminType;

    protected Admin() { }

    public Admin(String firstName, String lastName, String email, String passwordHash,
                 String idNumber, Department department, AdminType adminType) {
        super(firstName, lastName, email, passwordHash, idNumber, department);
        this.adminType = adminType;
    }

    @Override public String getRole() { return "ADMIN"; }
    @Override public boolean isAdmin() { return true; }

    public boolean isLibrarian() { return adminType == AdminType.LIBRARIAN; }
    public boolean isProfessorAdviser() { return adminType == AdminType.PROFESSOR_ADVISER; }

    public AdminType getAdminType() { return adminType; }
    public void setAdminType(AdminType v) { this.adminType = v; }
}
