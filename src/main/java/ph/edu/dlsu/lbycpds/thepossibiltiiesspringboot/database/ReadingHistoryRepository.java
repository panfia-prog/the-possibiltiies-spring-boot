package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

// Reading History Repository
// for storing and accessing methods related to finding the student's recently read paper

import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.util.List;
import java.util.Optional;

public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Integer> {
    Optional<ReadingHistory> findByStudentAndPaper(Student student, Paper paper);
    List<ReadingHistory> findTop10ByStudentOrderByLastReadAtDesc(Student student);
    List<ReadingHistory> findByStudent(Student student);
}
