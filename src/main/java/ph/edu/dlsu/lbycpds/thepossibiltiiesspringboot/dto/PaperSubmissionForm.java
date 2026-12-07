package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;

// Handling: year between 1990 and the current year. PDF checks (type and size) happen in FileStorageService.
// Fields: title, year, citation, authors, abstractText, department, categoryIds, PDF upload (filename + InputStream)

public class PaperSubmissionForm {
    public static final int MIN_YEAR = 1990;

    private String title;
    private int year;
    private String citation;
    private String authors;
    private String abstractText;
    private Department department;
    private Set<Integer> categoryIds = new HashSet<>();

    private String fileName;
    private String mimeType;
    private long fileSize;
    private transient InputStream pdfInputStream;

    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}

    public int getYear() {return year;}
    public void setYear(int year) {this.year = year;}

    public String getCitation() {return citation;}
    public void setCitation(String citation) {this.citation = citation;}

    public String getAuthors() {return authors;}
    public void setAuthors(String authors) {this.authors = authors;}

    public String getAbstractText() {return abstractText;}
    public void setAbstractText(String abstractText) {this.abstractText = abstractText;}

    public Department getDepartment() {return department;}
    public void setDepartment(Department department) {this.department = department;}

    public Set<Integer> getCategoryIds() {return categoryIds;}
    public void setCategoryIds(Set<Integer> categoryIds) {this.categoryIds = categoryIds == null ? new HashSet<>() : new HashSet<>(categoryIds);}

    public String getFileName() {return fileName;}
    public void setFileName(String fileName) {this.fileName = fileName;}

    public String getMimeType() {return mimeType;}
    public void setMimeType(String mimeType) {this.mimeType = mimeType;}

    public long getFileSize() {return fileSize;}
    public void setFileSize(long fileSize) {this.fileSize = fileSize;}

    public InputStream getPdfInputStream() {return pdfInputStream;}
    public void setPdfInputStream(InputStream pdfInputStream) {this.pdfInputStream = pdfInputStream;}

    public void validate() {
        int maxYear = LocalDate.now().getYear();
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (year < MIN_YEAR || year > maxYear) {
            throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + maxYear + ".");
        }
        if (authors == null || authors.isBlank()) {
            throw new IllegalArgumentException("Authors are required.");
        }
        if (department == null) {
            throw new IllegalArgumentException("Department is required.");
        }
    }
}
