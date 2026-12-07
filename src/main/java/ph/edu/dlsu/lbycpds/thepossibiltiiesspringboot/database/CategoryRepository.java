package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;

// Used by: CategoryService, DataInitializer
// Contains: Optional<Category> findByName(String), boolean existsByName(String)
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    Optional<Category> findByName(String name);
    boolean existsByName(String name);
}
