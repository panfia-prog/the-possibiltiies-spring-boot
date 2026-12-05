package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class Bm25ScorerTest {

    private InvertedIndex index;
    private Bm25Scorer scorer;

    private Paper paper(int id, String title, String abs) {
        Paper p = new Paper();
        p.setId(id);
        p.setTitle(title);
        p.setAbstractText(abs);
        return p;
    }

    @BeforeEach
    void setUp() {
        index = new InvertedIndex();
        scorer = new Bm25Scorer(index);
        index.add(paper(1, "Solar energy storage", "Batteries for solar panels"));
        index.add(paper(2, "Wind turbines", "Energy from wind"));
        index.add(paper(3, "Energy policy in the Philippines", "Policy on energy energy"));
    }

    @Test
    void tokenizerLowercasesAndDropsStopWords() {
        assertEquals(List.of("solar", "energy", "storage"),
                InvertedIndex.tokenize("The SOLAR energy, of Storage!"));
    }

    @Test
    void singleTermFindsOnlyMatchingPaper() {
        List<Bm25Scorer.Hit> hits = scorer.search("solar", 10);
        assertEquals(1, hits.size());
        assertEquals(1, hits.get(0).paperId());
    }

    @Test
    void rareWordBeatsCommonWord() {
        // "energy" is in all 3 papers (weak), "wind" is in 1 (strong)
        List<Bm25Scorer.Hit> hits = scorer.search("wind energy", 10);
        assertEquals(2, hits.get(0).paperId());
    }

    @Test
    void topNLimitsResults() {
        assertEquals(2, scorer.search("energy", 2).size());
    }

    @Test
    void emptyOrUnknownQueryReturnsNothing() {
        assertTrue(scorer.search("", 10).isEmpty());
        assertTrue(scorer.search("the of", 10).isEmpty());   // only stop words
        assertTrue(scorer.search("zebra", 10).isEmpty());
    }

    @Test
    void removedPaperIsNoLongerFound() {
        index.remove(1);
        assertTrue(scorer.search("solar", 10).isEmpty());
        assertEquals(2, index.docCount());
    }

    @Test
    void readdingUpdatesInsteadOfDuplicating() {
        index.add(paper(1, "Hydro power", "Rivers"));
        assertTrue(scorer.search("solar", 10).isEmpty());
        assertEquals(1, scorer.search("hydro", 10).get(0).paperId());
        assertEquals(3, index.docCount());
    }
}