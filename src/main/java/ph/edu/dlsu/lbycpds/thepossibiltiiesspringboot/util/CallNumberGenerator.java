package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util;
import java.util.Locale;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;

// Handling: The format is up to your team. It takes the sequence number as a parameter so it stays pure. PaperService supplies it from the repository count when a paper is approved.
// static String generate(Department, int year, int sequence), e.g. SHS-STEM-2025-0007

public class CallNumberGenerator {
    private CallNumberGenerator() {
    }

    public static String generate(Department department, int year, int sequence) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null.");
        }
        if (sequence <= 0) {
            throw new IllegalArgumentException("Sequence must be greater than zero.");
        }

        String deptToken = department.name()
                .trim()
                .replace('_', '-')
                .replaceAll("\\s+", "-")
                .toUpperCase(Locale.ROOT);

        String prefix = deptToken.startsWith("SHS-") ? deptToken : "SHS-" + deptToken;
        return String.format(Locale.ROOT, "%s-%04d-%04d", prefix, year, sequence);
    }
}