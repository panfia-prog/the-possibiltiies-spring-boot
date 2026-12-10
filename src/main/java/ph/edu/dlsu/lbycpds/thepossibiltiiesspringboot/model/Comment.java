package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// paper comments entity

@Entity
@Table(name = "paper_comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paper_id", nullable = false)
    private Paper paper;

    @Column(name = "author_name", length = 150)
    private String authorName;

    @Column(name = "comment_text", length = 2000)
    private String commentText;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @Column(name = "original_pdf_name", length = 255)
    private String originalPdfName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Comment() {
    }

    public Comment(Paper paper, String authorName, String commentText, String pdfPath, String originalPdfName) {
        this.paper = paper;
        this.authorName = authorName;
        this.commentText = commentText;
        this.pdfPath = pdfPath;
        this.originalPdfName = originalPdfName;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Paper getPaper() {
        return paper;
    }

    public void setPaper(Paper paper) {
        this.paper = paper;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public String getOriginalPdfName() {
        return originalPdfName;
    }

    public void setOriginalPdfName(String originalPdfName) {
        this.originalPdfName = originalPdfName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
