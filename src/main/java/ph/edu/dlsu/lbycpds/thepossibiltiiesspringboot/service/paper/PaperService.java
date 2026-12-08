package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

import jakarta.annotation.PostConstruct;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.BPlusTree;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;

// Public lists return APPROVED and catalogVisible papers only.
// CRUD, findApproved(), findById()

@Service
public class PaperService {
    private final PaperRepository paperRepository;
    private final BPlusTree<Integer> yearTree;

    public PaperService(PaperRepository paperRepository) {
        this.paperRepository = paperRepository;
        this.yearTree = new BPlusTree<>(Paper::getYear);
    }

    @PostConstruct
    public void buildYearTree() {
        List<Paper> publicPapers = findPublicCatalog();
        for (Paper paper : publicPapers) {
            yearTree.insert(paper);
        }
    }

    public void indexApprovedPaper(Paper paper) {
        if (paper != null && paper.getStatus() == PaperStatus.APPROVED) {
            yearTree.insert(paper);
        }
    }

    @Transactional
    public Paper save(Paper paper) {
        return paperRepository.save(paper);
    }

    @Transactional(readOnly = true)
    public Optional<Paper> findById(int id) {
        return paperRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Paper> findAll() {
        return paperRepository.findAll();
    }

    @Transactional
    public void deleteById(int id) {
        paperRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Paper> findApproved() {
        return paperRepository.findByStatusAndCatalogVisibleTrue(PaperStatus.APPROVED);
    }

    @Transactional(readOnly = true)
    public List<Paper> findPublicCatalog() {
        return paperRepository.findByStatusInAndCatalogVisibleTrue(
                List.of(PaperStatus.APPROVED, PaperStatus.ARCHIVED));
    }

    @Transactional(readOnly = true)
    public Optional<Paper> findPublicById(int id) {
        return paperRepository.findById(id)
                .filter(this::isPublicCatalogPaper);
    }

    @Transactional(readOnly = true)
    public Optional<Paper> findPublicByCallNumber(String callNumber) {
        if (callNumber == null || callNumber.isBlank()) {
            return Optional.empty();
        }
        return paperRepository.findByCallNumber(callNumber)
                .filter(this::isPublicCatalogPaper);
    }

    @Transactional(readOnly = true)
    public List<Paper> findByIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return paperRepository.findAllById(ids).stream()
                .filter(this::isPublicCatalogPaper)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Paper> findByYearRange(int from, int to) {
        if (from > to) {
            return Collections.emptyList();
        }
        return yearTree.rangeAscending(from, to).stream()
                .filter(this::isPublicCatalogPaper)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Paper> findByDepartment(Department d) {
        if (d == null) {
            return Collections.emptyList();
        }
        return findPublicCatalog().stream()
                .filter(paper -> paper.getDepartment() == d)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Paper> findByAuthor(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        String needle = text.toLowerCase();
        return findPublicCatalog().stream()
                .filter(paper -> paper.getAuthors() != null
                        && paper.getAuthors().toLowerCase().contains(needle))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Paper> findByCategory(Category c) {
        if (c == null) {
            return Collections.emptyList();
        }
        return findPublicCatalog().stream()
                .filter(paper -> {
                    Set<Category> cats = paper.getCategories();
                    return cats != null && cats.contains(c);
                })
                .collect(Collectors.toList());
    }

    private boolean isPublicCatalogPaper(Paper paper) {
        return paper != null
                && paper.isCatalogVisible()
//                && (paper.getStatus() == PaperStatus.APPROVED);
                //if want to show archived and approved
                && (paper.getStatus() == PaperStatus.APPROVED || paper.getStatus() == PaperStatus.ARCHIVED);
    }

    @Transactional(readOnly = true)
    public List<Paper> findBySubmittedBy(String submittedBy) {
        if (submittedBy == null || submittedBy.isBlank()) {
            return Collections.emptyList();
        }
        return paperRepository.findBySubmittedBy(submittedBy.trim());
    }

    @Transactional(readOnly = true)
    public boolean existsByCallNumber(String callNumber) {
        if (callNumber == null || callNumber.isBlank()) {
            return false;
        }
        return paperRepository.existsByCallNumber(callNumber.trim());
    }
}
