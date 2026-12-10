package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// for the specific admin type
// librarians are able to archive papers, view the submission queue, view logins, and view all the overall papers
// professors/advisers can approve or reject papers from the submission queue and view all the overall papers

public enum AdminType {
    LIBRARIAN("Librarian"),
    PROFESSOR_ADVISER("Professor/Adviser");

    private final String label;
    AdminType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
