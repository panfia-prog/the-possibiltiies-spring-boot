package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.CategoryRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Seeds initial categories and sample approved papers into the database on startup.
// Implements CommandLineRunner so Spring Boot executes run() right after the application context loads

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categories;
    private final PaperRepository papers;

    public DataInitializer(CategoryRepository categories, PaperRepository papers) {
        this.categories = categories;
        this.papers = papers;
    }

    @Override
    public void run(String... args) {
        // Order matters: seed categories first so sample papers can reference them
        seedCategories();
        seedSamplePapers();
    }

    // Adds the default academic categories if the categories table is currently empty
    private void seedCategories() {
        // Exit early to avoid duplicate categories on app restart
        if (categories.count() > 0) return;

        for (String name : List.of("Science and Technology", "Social Sciences", "Business and Economics",
                "Humanities", "Education", "Health and Medicine")) {
            categories.save(new Category(name));
        }
        log.info("Seeded {} categories", categories.count());
    }

    // Adds three sample approved STEM papers if the papers table is currently empty
    private void seedSamplePapers() {
        // Exit early to avoid duplicating sample papers on app restart
        if (papers.count() > 0) return;

        // Fetch existing categories
        // exit early if none exist since papers require a category
        List<Category> cats = categories.findAll();
        if (cats.isEmpty()) return;

        // Sample records ordered as: {call number, title, authors, abstract, year}
        String[][] samples = {
                {"SEED-0001",
                        "Analyzing the Theoretical and Measured Resistance of a Potentiometer in a " +
                                "Series Circuit",
                        "Kristinne De Vijfde Pelayo, Cielou Raya, Sofia Tomas and Angel Torralba",
                        "This study aimed to determine the accuracy of the theoretical resistance by comparing the percent difference between it and the actual resistance.",
                        "2025"},
                {"SEED-0002",
                        "Correlation of Global Temperatures and Typhoons in the Philippines",
                        "Mackxene Costa, Lorenzo Cruz, Sofia Tomas, Angel Torralba",
                        "This study aimed to find the correlation between the frequency and average peak intensity of typhoons with the global temperature anomaly.",
                        "2024"},
                {"SEED-0003",
                        "Sustained Operating Tracked Environment Resistant Incident Automaton " +
                                "(SOTERIA): A Search-Focused Amphibious Robot for Flood Disasters",
                        "TODO: real authors",                                        // TODO replace
                        "TODO: real abstract",                                       // TODO replace
                        "2024"}
        };

        for (String[] s : samples) {
            Paper p = new Paper();
            p.setCallNumber(s[0]);                                          // Required unique catalog identifier
            p.setTitle(s[1].trim());
            p.setAuthors(s[2].trim());
            p.setAbstractText(s[3].trim());
            p.setYear(Integer.parseInt(s[4]));
            // Auto-format a standard bibliographic citation from authors, year, and title
            p.setCitation(s[2].trim() + " (" + s[4] + "). " + s[1].trim() + ".");
            p.setDepartment(Department.STEM);
            // Mark as APPROVED and visible so these sample records appear immediately in the public catalog
            p.setStatus(PaperStatus.APPROVED);
            p.setCatalogVisible(true);
            p.setSubmittedBy("seed");
            p.setSubmittedAt(LocalDateTime.now());
            p.setReviewedBy("seed");

            // Attach the first seeded category ("Science and Technology") to match the STEM department
            Set<Category> set = new HashSet<>();
            set.add(cats.get(0));
            p.setCategories(set);

            papers.save(p);
        }
        log.info("Seeded {} sample papers", papers.count());
    }
}