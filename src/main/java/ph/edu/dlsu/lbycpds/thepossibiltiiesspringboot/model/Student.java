package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Email must end in @dlsu.edu.ph.

import jakarta.persistence.Entity;
import jakarta.persistence.Table;


@Entity
@Table(name = "students")
public class Student extends User {

    protected Student() { }

    public Student(String firstName, String lastName, String email, String passwordHash,
                   String idNumber, Department department) {
        super(firstName, lastName, email, passwordHash, idNumber, department);
    }

    @Override public String getRole() { return "STUDENT"; }
    @Override public boolean isStudent() { return true; }
}
