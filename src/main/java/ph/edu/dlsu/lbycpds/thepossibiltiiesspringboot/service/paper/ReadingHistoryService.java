package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// Called from PdfViewerView when it opens.
// Contains: markRead, recent(student, n)

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.ReadingHistoryRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReadingHistoryService {

    private final ReadingHistoryRepository repository;

    public ReadingHistoryService(ReadingHistoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void markRead(Student student, Paper paper) {
        ReadingHistory entry = repository.findByStudentAndPaper(student, paper)
                .orElseGet(() -> new ReadingHistory(student, paper));
        entry.setLastReadAt(LocalDateTime.now());
        repository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<ReadingHistory> recent(Student student, int n) {
        return repository.findTop10ByStudentOrderByLastReadAtDesc(student)
                .stream().limit(n).toList();
    }
}
