package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;

// Category Repository
// for storing and accessing the categories in Jpa Repository

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    Optional<Category> findByName(String name);
}
