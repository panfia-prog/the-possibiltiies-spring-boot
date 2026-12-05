package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Used by: CollectionService
// Contains: List<PaperCollection> findByOwner(Student), Optional<PaperCollection> findByIdAndOwner(Long, Student)

import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.util.List;
import java.util.Optional;

public interface PaperCollectionRepository extends JpaRepository<PaperCollection, Integer> {
    List<PaperCollection> findByOwner(Student owner);
    Optional<PaperCollection> findByIdAndOwner(int id, Student owner);
    boolean existsByOwnerAndName(Student owner, String name);
}
