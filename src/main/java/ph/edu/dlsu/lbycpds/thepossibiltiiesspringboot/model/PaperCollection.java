package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// A student can have many collections.
// contains: id, name, owner (Student), Set<Paper>

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class PaperCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    private Student owner;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Paper> papers = new HashSet<>();

    protected PaperCollection() { }                       // required by JPA

    public PaperCollection(String name, Student owner) {
        this.name = name;
        this.owner = owner;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Student getOwner() { return owner; }
    public Set<Paper> getPapers() { return papers; }
}
