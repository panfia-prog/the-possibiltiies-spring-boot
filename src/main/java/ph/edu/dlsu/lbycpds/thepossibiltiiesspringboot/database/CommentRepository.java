package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Comment;

// Comment Repository
// For storing and finding comments


public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPaperIdOrderByCreatedAtDesc(int paperId);
}