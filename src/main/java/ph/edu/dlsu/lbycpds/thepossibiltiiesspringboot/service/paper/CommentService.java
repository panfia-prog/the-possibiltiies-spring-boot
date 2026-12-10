package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Comment;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.CommentRepository;

// reviewers can upload a PDF of their comments when approving or rejecting the paper
// Data Structures Used: List

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final FileStorageService fileStorageService;

    public CommentService(CommentRepository commentRepository, FileStorageService fileStorageService) {
        this.commentRepository = commentRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Comment addPdfComment(
            Paper paper,
            Admin reviewer,
            String commentText,
            String originalFileName,
            String mimeType,
            long fileSize,
            InputStream pdfContent) throws IOException {
        if (paper == null) {
            throw new IllegalArgumentException("Paper is required.");
        }

        String savedPath = fileStorageService.saveCommentForPaper(
                paper,
                originalFileName,
                mimeType,
                fileSize,
                pdfContent);

        String authorName = (reviewer != null && reviewer.getFullName() != null && !reviewer.getFullName().isBlank())
                ? reviewer.getFullName()
                : "Admin";

        Comment comment = new Comment(paper, authorName, commentText, savedPath, originalFileName);
        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> findByPaperId(int paperId) {
        return commentRepository.findByPaperIdOrderByCreatedAtDesc(paperId);
    }
}