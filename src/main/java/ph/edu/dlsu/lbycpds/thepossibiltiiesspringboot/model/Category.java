package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Many-to-many with Paper.
// Contains: id, name

import jakarta.persistence.*;

@Entity
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false)
    private String name;

    protected Category() { }                 // required by JPA

    public Category(String name) {
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; } //added a setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Categories are unique by name, so name is the safe thing to compare.
    // (Unlike an id, a name does not change when the row is first saved,
    // so it is safe inside a Set.)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category other)) return false;
        return name != null && name.equals(other.getName());
    }

    @Override
    public int hashCode() {
        return name == null ? 0 : name.hashCode();
    }
}
