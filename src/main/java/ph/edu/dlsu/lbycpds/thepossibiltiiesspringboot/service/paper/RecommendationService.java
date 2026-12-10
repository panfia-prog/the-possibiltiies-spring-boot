package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// Take the categories from the student's history and collections, then return unread approved papers in those categories.
// Data Structures Used: List, Priority Queue
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.util.*;

@Service
public class RecommendationService {

    private static final int LIMIT = 6;

    private final PaperService paperService;
    private final ReadingHistoryRepository historyRepository;
    private final PaperCollectionRepository collectionRepository;

    public RecommendationService(PaperService paperService,
                                 ReadingHistoryRepository historyRepository,
                                 PaperCollectionRepository collectionRepository) {
        this.paperService = paperService;
        this.historyRepository = historyRepository;
        this.collectionRepository = collectionRepository;
    }

    @Transactional(readOnly = true)
    public List<Paper> recommendFor(Student student) {
        // 1. What has the student read, and which categories interest them?
        Set<Integer> readIds = new HashSet<>();
        Set<String> interests = new HashSet<>();
        for (ReadingHistory entry : historyRepository.findByStudent(student)) {
            readIds.add(entry.getPaper().getId());
            addCategoryNames(interests, entry.getPaper());
        }
        for (PaperCollection collection : collectionRepository.findByOwner(student)) {
            for (Paper paper : collection.getPapers()) {
                addCategoryNames(interests, paper);
            }
        }

        // 2. Candidates: approved papers they have not read
        List<Paper> candidates = paperService.findApproved().stream()
                .filter(p -> !readIds.contains(p.getId()))
                .toList();

        // 3. Nothing to go on yet: show the newest papers
        if (interests.isEmpty()) {
            return candidates.stream()
                    .sorted(Comparator.comparingInt(Paper::getYear).reversed())
                    .limit(LIMIT)
                    .toList();
        }

        // 4. Score by shared categories, keep the best LIMIT with a min-heap
        Comparator<Scored> order = Comparator.comparingInt(Scored::score)
                .thenComparingInt(s -> s.paper().getYear());
        PriorityQueue<Scored> heap = new PriorityQueue<>(order);

        for (Paper paper : candidates) {
            int score = 0;
            for (Category category : paper.getCategories()) {
                if (interests.contains(category.getName())) score++;
            }
            if (score == 0) continue;
            heap.offer(new Scored(paper, score));
            if (heap.size() > LIMIT) heap.poll();              // drop the weakest
        }

        List<Scored> best = new ArrayList<>(heap);
        best.sort(order.reversed());
        return best.stream().map(Scored::paper).toList();
    }

    private void addCategoryNames(Set<String> names, Paper paper) {
        for (Category category : paper.getCategories()) {
            names.add(category.getName());
        }
    }

    private record Scored(Paper paper, int score) { }
}
