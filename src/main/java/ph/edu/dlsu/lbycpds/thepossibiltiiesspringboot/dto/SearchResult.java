package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

// Returned by PaperSearchService, already ordered by score (highest first).
public class SearchResult {

    private final Paper paper;
    private final double score;

    public SearchResult(Paper paper, double score) {
        this.paper = paper;
        this.score = score;
    }

    public Paper getPaper() { return paper; }
    public double getScore() { return score; }
}