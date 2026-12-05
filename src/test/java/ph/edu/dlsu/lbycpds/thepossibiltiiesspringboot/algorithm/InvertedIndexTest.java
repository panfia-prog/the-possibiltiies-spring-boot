package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvertedIndexTest {
    @Test
    void lowercasesStripsPunctuationAndDropsStopWords() {
        assertEquals(List.of("solar", "energy", "storage"),
                InvertedIndex.tokenize("The SOLAR energy, of Storage!"));
    }

    @Test
    void nullGivesEmptyList() {
        assertTrue(InvertedIndex.tokenize(null).isEmpty());
    }

    @Test
    void leadingPunctuationDoesNotCreateAnEmptyWord() {
        assertEquals(List.of("wind"), InvertedIndex.tokenize("...wind"));
    }
}