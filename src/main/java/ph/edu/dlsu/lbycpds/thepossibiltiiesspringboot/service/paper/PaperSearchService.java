package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// builds and uses InvertedIndex plus Bm25Scorer
// rebuilds the index when a paper is approved
// Data Structures Used: Inverted Index, List, HashMap

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.SearchResult;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.util.*;

@Service
public class PaperSearchService {

    private static final int MAX_RESULTS = 50;

    private final PaperService paperService;
    private final InvertedIndex index = new InvertedIndex();
    private final Bm25Scorer scorer = new Bm25Scorer(index);

    public PaperSearchService(PaperService paperService) {
        this.paperService = paperService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void rebuildIndex() {
        index.clear();
        for (Paper paper : paperService.findPublicCatalog()) {
            index.add(paper);
        }
    }

    public synchronized List<SearchResult> search(String query) {
        List<Bm25Scorer.Hit> hits = scorer.search(query, MAX_RESULTS);
        if (hits.isEmpty()) return List.of();

        List<Integer> ids = hits.stream().map(Bm25Scorer.Hit::paperId).toList();
        Map<Integer, Paper> byId = new HashMap<>();
        for (Paper paper : paperService.findByIds(ids)) {
            byId.put(paper.getId(), paper);
        }

        List<SearchResult> results = new ArrayList<>();
        for (Bm25Scorer.Hit hit : hits) {                 // loop over HITS to keep score order
            Paper paper = byId.get(hit.paperId());
            if (paper != null) {                          // skip papers hidden since indexing
                results.add(new SearchResult(paper, hit.score()));
            }
        }
        return results;
    }

    public synchronized void refreshPaper(Paper paper) {
        if (shouldBeIndexed(paper)) {
            index.add(paper);                             // add() replaces any old copy
        } else {
            index.remove(paper.getId());
        }
    }

    public synchronized void removePaper(int paperId) {
        index.remove(paperId);
    }

    private boolean shouldBeIndexed(Paper paper) {
        return paper.isCatalogVisible()
                && (paper.getStatus() == PaperStatus.APPROVED
                || paper.getStatus() == PaperStatus.ARCHIVED);
    }
}
