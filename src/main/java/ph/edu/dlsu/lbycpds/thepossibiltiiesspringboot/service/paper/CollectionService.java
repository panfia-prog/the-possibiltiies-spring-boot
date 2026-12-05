package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// Only the owner can change their collection.
// Contains: create, rename, add paper, remove paper

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperCollectionRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.AccessDeniedException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception.ValidationException;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import java.util.List;

@Service
public class CollectionService {

    private static final int MAX_NAME_LENGTH = 60;

    private final PaperCollectionRepository repository;
    private final PaperService paperService;

    public CollectionService(PaperCollectionRepository repository, PaperService paperService) {
        this.repository = repository;
        this.paperService = paperService;
    }

    @Transactional
    public PaperCollection create(Student owner, String name) {
        String clean = cleanName(name);
        if (repository.existsByOwnerAndName(owner, clean)) {
            throw new ValidationException("You already have a collection named \"" + clean + "\".");
        }
        return repository.save(new PaperCollection(clean, owner));
    }

    @Transactional
    public void rename(Student owner, int collectionId, String newName) {
        PaperCollection collection = getOwned(owner, collectionId);
        String clean = cleanName(newName);
        if (!clean.equals(collection.getName()) && repository.existsByOwnerAndName(owner, clean)) {
            throw new ValidationException("You already have a collection named \"" + clean + "\".");
        }
        collection.setName(clean);
        repository.save(collection);
    }

    @Transactional
    public void addPaper(Student owner, int collectionId, int paperId) {
        PaperCollection collection = getOwned(owner, collectionId);
        Paper paper = paperService.findPublicById(paperId)
                .orElseThrow(() -> new ValidationException("That paper is not available."));
        collection.getPapers().add(paper);               // a Set ignores duplicates
        repository.save(collection);
    }

    @Transactional
    public void removePaper(Student owner, int collectionId, int paperId) {
        PaperCollection collection = getOwned(owner, collectionId);
        collection.getPapers().removeIf(p -> p.getId() == paperId);
        repository.save(collection);
    }

    @Transactional(readOnly = true)
    public List<PaperCollection> listFor(Student owner) {
        return repository.findByOwner(owner);
    }

    private PaperCollection getOwned(Student owner, int collectionId) {
        return repository.findByIdAndOwner(collectionId, owner)
                .orElseThrow(() -> new AccessDeniedException("That collection is not yours."));
    }

    private String cleanName(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) throw new ValidationException("Give the collection a name.");
        if (clean.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Names can be at most " + MAX_NAME_LENGTH + " characters.");
        }
        return clean;
    }
}
