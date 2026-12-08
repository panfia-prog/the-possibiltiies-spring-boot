package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Used by: PaperService, PaperReviewService, search index rebuild
// Contains:
// List<Paper> findByStatus(PaperStatus),
// List<Paper> findByStatusAndCatalogVisibleTrue(PaperStatus),
// List<Paper> findByStatusOrderBySubmittedAtAsc(PaperStatus) (the FIFO queue),
// List<Paper> findByStatusAndDepartment(...),
// boolean existsByCallNumber(String), List<Paper>
// findBySubmittedBy(Student)

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;

public interface PaperRepository extends JpaRepository<Paper, Integer> {
    List<Paper> findByStatus(PaperStatus status);
    List<Paper> findByStatusAndCatalogVisibleTrue(PaperStatus status);
    List<Paper> findByStatusAndCatalogVisibleTrueOrderBySubmittedAtAsc(PaperStatus status);
    List<Paper> findByStatusOrderBySubmittedAtAsc(PaperStatus status); //FIFO queue
    List<Paper> findByStatusAndDepartment(PaperStatus status, Department department);
    boolean existsByCallNumber(String callNumber);
    List<Paper> findBySubmittedBy(String submittedBy);
    List<Paper> findByStatusInAndCatalogVisibleTrue(Collection<PaperStatus> statuses); //for public catalog
    List<Paper> findByAuthorsContainingIgnoreCase(String author); //author filter
    Optional<Paper> findByCallNumber(String callNumber);
}
