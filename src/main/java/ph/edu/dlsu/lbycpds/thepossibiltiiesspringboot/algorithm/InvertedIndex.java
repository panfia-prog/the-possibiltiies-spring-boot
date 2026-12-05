package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm;

// Lowercase and split titles, abstracts and keywords. Provide add(paper) and lookup(term).
// Contains: Map<String, Set<Long>> from word to paper ids

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

import java.util.*;

public class InvertedIndex {

    /* Take the keywords from the search bar it should:
        - throw away stop words
        - split on anything that is not a letter or digit
        - return an empty list if text is null
        - lowercase all user input
        - return remaining words in order
     */

    // Remove stop words
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
            "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
            "to", "was", "were", "will", "with"
    );

    // Split everytime it's not (^) a letter \\p{L} or (+) a digit \\{Nd}
    private static final String DELIMITER_REGEX = "[^\\p{L}\\p{Nd}]+";

    // Check if searchbar is null, list of relevant text
    public static List<String> tokenize(String text){
        if (text == null || text.isBlank()){
            return List.of();
        }

        return Arrays.stream(text.split(DELIMITER_REGEX))
                .filter(token -> !token.isEmpty()) // for the Delimiter
                .map(token -> token.toLowerCase(Locale.ROOT)) // to lowercase
                .filter(token -> !STOP_WORDS.contains(token)) // for stop words
                .toList(); // to create a list
    }

    // term -> (paperId -> how many times the term appears in that paper)
    // Map<String, "List<Integer">> index = new HashMap<>();
    // "List<Integer" - for the document IDs
    // Example: index.put("healthcare", List.of(2, 5, 8));
    private final Map<String, Map<Integer, Integer>> postings = new HashMap<>();
    // paperId -> number of tokens in that paper
    private final Map<Integer, Integer> docLengths = new HashMap<>();
    private int totalLength = 0;

    public void add(Paper paper) {
        remove(paper.getId());               // adding twice = update, not duplicate

        List<String> tokens = new ArrayList<>();
        tokens.addAll(tokenize(paper.getTitle()));
        tokens.addAll(tokenize(paper.getTitle()));   // title counted twice = title matters more
        tokens.addAll(tokenize(paper.getAuthors()));
        tokens.addAll(tokenize(paper.getAbstractText()));
        tokens.addAll(tokenize(paper.getCitation()));

        for (String term : tokens) {
            postings.computeIfAbsent(term, k -> new HashMap<>())
                    .merge(paper.getId(), 1, Integer::sum);
        }
        docLengths.put(paper.getId(), tokens.size());
        totalLength += tokens.size();
    }

    public void remove(int paperId) {
        Integer length = docLengths.remove(paperId);
        if (length == null) return;                  // wasn't indexed
        totalLength -= length;
        postings.values().forEach(m -> m.remove(paperId));
        postings.values().removeIf(Map::isEmpty);    // drop terms nobody uses now
    }

    public Map<Integer, Integer> postings(String term) {
        return postings.getOrDefault(term, Collections.emptyMap());
    }
    public int docLength(int paperId) { return docLengths.getOrDefault(paperId, 0); }
    public int docCount() { return docLengths.size(); }
    public double avgDocLength() {
        return docLengths.isEmpty() ? 0 : (double) totalLength / docLengths.size();
    }
    public void clear() { postings.clear(); docLengths.clear(); totalLength = 0; }
}
