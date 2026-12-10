package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// service used for all things related to altering the paper status
// student submits a paper that gets added to the queue
// professor/adviser can view the queue and approve or reject a paper
// librarians can archive and unarchive papers
// Data Structures Used: Array Deque, List

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;

@Service
public class PaperReviewService {
    private final PaperRepository paperRepository;
    private final PaperService paperService;
    private final PaperSearchService paperSearchService;
    private final ObjectProvider<SearchIndexHook> searchIndexHookProvider;

    public interface SearchIndexHook {
        void refreshPaper(Paper paper);
        void removePaper(int paperId);
    }

    public PaperReviewService(
            PaperRepository paperRepository,
            PaperService paperService, PaperSearchService paperSearchService,
            ObjectProvider<SearchIndexHook> searchIndexHookProvider) {
        this.paperRepository = paperRepository;
        this.paperService = paperService;
        this.paperSearchService = paperSearchService;
        this.searchIndexHookProvider = searchIndexHookProvider;
    }

    @Transactional
    public Paper submit(Paper paper, String submittedByEmail) {
        paper.setStatus(PaperStatus.PENDING);
        paper.setCatalogVisible(false);
        paper.setSubmittedBy(submittedByEmail);
        if (paper.getSubmittedAt() == null) {
            paper.setSubmittedAt(LocalDateTime.now());
        }
        return paperRepository.save(paper);
    }

    @Transactional(readOnly = true)
    public Queue<Paper> pendingQueue() {
        return new ArrayDeque<>(paperRepository.findByStatusOrderBySubmittedAtAsc(PaperStatus.PENDING));
    }

    @Transactional(readOnly = true)
    public Queue<Paper> pendingQueueForDepartment(Department department) {
        List<Paper> deptPending = paperRepository.findByStatusAndDepartment(PaperStatus.PENDING, department)
                .stream()
                .sorted(Comparator.comparing(Paper::getSubmittedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return new ArrayDeque<>(deptPending);
    }

    @Transactional
    public Paper approve(int paperId, Admin reviewer) {
        Paper paper = getPaperOrThrow(paperId);
        requireAdviserForDepartment(reviewer, paper.getDepartment());
        paper.setStatus(PaperStatus.APPROVED);
        paper.setCatalogVisible(true);
        paper.setReviewedBy(reviewer.getEmail());
        Paper saved = paperRepository.save(paper);
        paperService.indexApprovedPaper(saved);
        paperSearchService.refreshPaper(saved);
        notifyRefresh(saved);
        return saved;
    }

    @Transactional
    public Paper reject(int paperId, Admin reviewer) {
        Paper paper = getPaperOrThrow(paperId);
        requireAdviserForDepartment(reviewer, paper.getDepartment());
        paper.setStatus(PaperStatus.REJECTED);
        paper.setCatalogVisible(false);
        paper.setReviewedBy(reviewer.getEmail());
        Paper saved = paperRepository.save(paper);
        notifyRemove(saved.getId());
        return saved;
    }

    @Transactional
    public Paper archive(int paperId, Admin librarian) {
        Paper paper = getPaperOrThrow(paperId);
        requireLibrarian(librarian);
        paper.setStatus(PaperStatus.ARCHIVED);
        paper.setReviewedBy(librarian.getEmail());
        Paper saved = paperRepository.save(paper);
        notifyRefresh(saved);
        return saved;
    }

    @Transactional
    public Paper unarchive(int paperId, Admin librarian) {
        Paper paper = getPaperOrThrow(paperId);
        requireLibrarian(librarian);
        paper.setStatus(PaperStatus.APPROVED);
        paper.setReviewedBy(librarian.getEmail());
        Paper saved = paperRepository.save(paper);
        paperService.indexApprovedPaper(saved);
        notifyRefresh(saved);
        return saved;
    }

    private Paper getPaperOrThrow(int paperId) {
        return paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + paperId));
    }

    private void requireAdviserForDepartment(Admin reviewer, Department department) {
        if (reviewer == null || reviewer.getAdminType() != AdminType.PROFESSOR_ADVISER
                || reviewer.getDepartment() != department) {
            throw new SecurityException("Only a Professor/Adviser for this department can perform this action.");
        }
    }

    private void requireLibrarian(Admin admin) {
        if (admin == null || admin.getAdminType() != AdminType.LIBRARIAN) {
            throw new SecurityException("Only a Librarian can perform this action.");
        }
    }

    private void notifyRefresh(Paper paper) {
        SearchIndexHook hook = searchIndexHookProvider.getIfAvailable();
        if (hook != null) {
            hook.refreshPaper(paper);
        }
    }

    private void notifyRemove(int paperId) {
        SearchIndexHook hook = searchIndexHookProvider.getIfAvailable();
        if (hook != null) {
            hook.removePaper(paperId);
        }
    }
}
