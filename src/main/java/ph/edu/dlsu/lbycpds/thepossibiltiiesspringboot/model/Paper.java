package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Status drives everything: PENDING -> APPROVED or REJECTED, then ARCHIVED.
// An archived paper keeps its details but hides the PDF.

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Paper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;                       // system generated, the key used everywhere

    @Column(unique = true, nullable = false)
    private String callNumber;            // catalog data from the library, for display and lookup

    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "publication_year")
    private int year;

    @Column(length = 1000)
    private String citation;

    @Column(length = 500)
    private String authors;

    @Column(length = 5000)
    private String abstractText;

    private String pdfPath;

    @Enumerated(EnumType.STRING)
    private Department department;       // this is also the strand

    @Enumerated(EnumType.STRING)
    private PaperStatus status = PaperStatus.PENDING;

    private boolean catalogVisible;
    private String submittedBy;           // see question 1 below
    private LocalDateTime submittedAt;
    private String reviewedBy;

    @ManyToMany
    private Set<Category> categories = new HashSet<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCallNumber() { return callNumber; }
    public void setCallNumber(String callNumber) { this.callNumber = callNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getCitation() { return citation; }
    public void setCitation(String citation) { this.citation = citation; }

    public String getAuthors() { return authors; }
    public void setAuthors(String authors) { this.authors = authors; }

    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public PaperStatus getStatus() { return status; }
    public void setStatus(PaperStatus status) { this.status = status; }

    public boolean isCatalogVisible() { return catalogVisible; }
    public void setCatalogVisible(boolean catalogVisible) { this.catalogVisible = catalogVisible; }

    public String getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(String submittedBy) { this.submittedBy = submittedBy; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public Set<Category> getCategories() { return categories; }
    public void setCategories(Set<Category> categories) { this.categories = categories; }

    // Equal when both are saved and have the same id. An unsaved paper (id 0) only equals itself.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Paper other)) return false;
        return id != 0 && id == other.getId();
    }

    // Constant on purpose: the id changes when the paper is first saved,
    // and a changing hashCode would break any Set that already holds the paper.
    @Override
    public int hashCode() { return Paper.class.hashCode(); }
}