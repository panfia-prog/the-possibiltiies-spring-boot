package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// Seed the categories at startup.
// Contains: list, create, assign
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.CategoryRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> list() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        String trimmed = name.trim();
        return categoryRepository.findByName(trimmed)
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setName(trimmed);
                    return categoryRepository.save(c);
                });
    }

    @Transactional
    public Paper assign(Paper paper, Set<Category> categories) {
        if (paper == null) {
            throw new IllegalArgumentException("Paper cannot be null.");
        }
        paper.setCategories(categories == null ? new HashSet<>() : new HashSet<>(categories));
        return paper;
    }
}
