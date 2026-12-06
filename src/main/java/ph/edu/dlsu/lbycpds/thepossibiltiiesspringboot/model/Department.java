package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model;

// One enum used by both registration forms.
//Contains: SHS strand/department values

public enum Department {
    ABM("Accountancy, Business and Management"),
    STEM("Science, Technology, Engineering and Mathematics"),
    HUMSS("Humanities and Social Sciences"),
    GAS("General Academic Strand"),
    ICT("Information and Communications Technology");

    private final String label;
    Department(String label) { this.label = label; }
    public String getLabel() { return label; }
}
