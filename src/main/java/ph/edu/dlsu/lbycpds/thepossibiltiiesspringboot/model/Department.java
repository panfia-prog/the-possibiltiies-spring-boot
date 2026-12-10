package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// specific department types

public enum Department {
    ABM("Accountancy, Business and Management"),
    STEM("Science, Technology, Engineering and Mathematics"),
    HUMSS("Humanities and Social Sciences"),
    GAS("General Academic Strand"),
    ICT("Information and Communications Technology"),
    LIBRARIAN("Librarian");

    private final String label;
    Department(String label) { this.label = label; }
    public String getLabel() { return label; }
}