package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// Professor/Adviser reviews, verifies, edits and approves papers for their own department. Librarian archives papers and controls catalog visibility.
// Contains:LIBRARIAN, PROFESSOR_ADVISER

public enum AdminType {
    LIBRARIAN("Librarian"),
    PROFESSOR_ADVISER("Professor/Adviser");

    private final String label;
    AdminType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
