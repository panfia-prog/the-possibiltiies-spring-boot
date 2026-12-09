package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPaperIdOrderByCreatedAtDesc(int paperId);
}