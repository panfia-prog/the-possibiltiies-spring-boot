package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Update the timestamp if the pair already exists. Use it for "recently read" and recommendations.
// contains: student, paper, lastReadAt

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "paper_id"}))
public class ReadingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private Paper paper;

    private LocalDateTime lastReadAt;

    protected ReadingHistory() { }

    public ReadingHistory(Student student, Paper paper) {
        this.student = student;
        this.paper = paper;
    }

    public int getId() { return id; }
    public Student getStudent() { return student; }
    public Paper getPaper() { return paper; }
    public LocalDateTime getLastReadAt() { return lastReadAt; }
    public void setLastReadAt(LocalDateTime lastReadAt) { this.lastReadAt = lastReadAt; }
}
