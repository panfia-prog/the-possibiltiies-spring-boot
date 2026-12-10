package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

// BM25 Scorer Algorithm
// Ranks matches. A PriorityQueue returns the top N.
// Data Structures Used: List, HashMap, PriorityQueue, ArrayList

import java.util.*;

public class Bm25Scorer {
    public record Hit(int paperId, double score) {}

    private static final double K1 = 1.2;   // how fast extra occurrences stop helping
    private static final double B = 0.75;   // how strongly length is corrected

    private final InvertedIndex index;

    public Bm25Scorer(InvertedIndex index) {
        this.index = index;
    }

    public List<Hit> search(String query, int topN) {
        List<String> terms = InvertedIndex.tokenize(query);
        if (terms.isEmpty() || topN <= 0) return List.of();

        int n = index.docCount();
        double avgLen = index.avgDocLength();
        Map<Integer, Double> scores = new HashMap<>();

        for (String term : new LinkedHashSet<>(terms)) {   // repeated query words count once
            Map<Integer, Integer> posting = index.postings(term);
            int df = posting.size();                        // papers containing the term
            if (df == 0) continue;

            double idf = Math.log(1 + (n - df + 0.5) / (df + 0.5));

            for (Map.Entry<Integer, Integer> e : posting.entrySet()) {
                int paperId = e.getKey();
                int tf = e.getValue();
                double norm = tf + K1 * (1 - B + B * index.docLength(paperId) / avgLen);
                double termScore = idf * tf * (K1 + 1) / norm;
                scores.merge(paperId, termScore, Double::sum);
            }
        }

        // keep only the best topN using a min-heap
        PriorityQueue<Hit> heap = new PriorityQueue<>(Comparator.comparingDouble(Hit::score));
        for (Map.Entry<Integer, Double> e : scores.entrySet()) {
            heap.offer(new Hit(e.getKey(), e.getValue()));
            if (heap.size() > topN) heap.poll();            // throw away the current worst
        }

        List<Hit> result = new ArrayList<>(heap);
        result.sort(Comparator.comparingDouble(Hit::score).reversed()
                .thenComparingInt(Hit::paperId));
        return result;
    }
}
