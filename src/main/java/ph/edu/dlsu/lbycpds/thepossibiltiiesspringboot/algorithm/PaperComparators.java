package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

// Paper Comparator
// used as the comparator for the merge sort
// can compare papers by year, title, call number and author

import java.util.Comparator;
import java.util.Locale;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

public final class PaperComparators {

    private PaperComparators() {
    }

    public static final Comparator<Paper> BY_YEAR =
            Comparator.comparingInt(Paper::getYear)
                    .thenComparing(Paper::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));

    public static final Comparator<Paper> BY_TITLE =
            Comparator.comparing(Paper::getTitle, Comparator.nullsLast(String::compareToIgnoreCase))
                    .thenComparingInt(Paper::getYear);

    public static final Comparator<Paper> BY_CALL_NUMBER =
            Comparator.comparing(Paper::getCallNumber, Comparator.nullsLast(String::compareToIgnoreCase))
                    .thenComparing(Paper::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
    public static final Comparator<Paper> BY_AUTHOR =
            Comparator.comparing(Paper::getAuthors, Comparator.nullsLast(String::compareToIgnoreCase))
                    .thenComparingInt(Paper::getYear);

    public static Comparator<Paper> byField(String field) {
        if (field == null) {
            return BY_YEAR;
        }
        return switch (field.trim().toLowerCase(Locale.ROOT)) {
            case "title" -> BY_TITLE;
            case "callnumber", "call_number", "call" -> BY_CALL_NUMBER;
            case "author", "authors" -> BY_AUTHOR;
            default -> BY_YEAR;
        };
    }

    public static Comparator<Paper> forField(String field, boolean asc) {
        Comparator<Paper> comparator = byField(field);
        return asc ? comparator : comparator.reversed();
    }
}