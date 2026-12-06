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
        seedCategories();
        seedSamplePapers();
    }

    private void seedCategories() {
        if (categories.count() > 0) return;

        for (String name : List.of("Science and Technology", "Social Sciences", "Business and Economics",
                "Humanities", "Education", "Health and Medicine")) {
            categories.save(new Category(name));
        }
        log.info("Seeded {} categories", categories.count());
    }

    private void seedSamplePapers() {
        if (papers.count() > 0) return;

        // gets existing categories
        List<Category> cats = categories.findAll();
        if (cats.isEmpty()) return;

        // {call number, title, authors, abstract, year}
        // {call number, title, authors, abstract, year}
        String[][] samples = {
                {"STEM-2025-001",
                        "Analyzing the Theoretical and Measured Resistance of a Potentiometer in a Series Circuit",
                        "Kristinne De Vijfde Pelayo, Cielou Raya, Sofia Tomas and Angel Torralba",
                        "This study aimed to determine the accuracy of the theoretical resistance by comparing the percent difference between it and the actual resistance.",
                        "2025"},
                {"STEM-2024-002",
                        "Correlation of Global Temperatures and Typhoons in the Philippines",
                        "Mackxene Costa, Lorenzo Cruz, Sofia Tomas, Angel Torralba",
                        "This study aimed to find the correlation between the frequency and average peak intensity of typhoons with the global temperature anomaly.",
                        "2024"},
                {"STEM-2023-003",
                        "Sustained Operating Tracked Environment Resistant Incident Automaton (SOTERIA): A Search-Focused Amphibious Robot for Flood Disasters",
                        "Sofia Tomas, Lorenzo Cruz and Julleanne Torralba",
                        "The prototype smoothly traverses through dirt and a mix of dirt and gravel but struggles with obstacles.",
                        "2023"},
                {"STEM-2026-004",
                        "Analyzing Solutions with a DIY 3D-Printed Spectrometer Utilizing LEDs and a Python-based Analysis Software",
                        "Sofia Tomas and Cielou Raya",
                        "This study aimed to design and construct a low-cost DIY spectrometer with a 3D-printed housing utilizing an ESP32-CAM, DVD diffraction grating, and different colored LEDs.",
                        "2026"}
        };

        for (String[] s : samples) {
            Paper p = new Paper();
            p.setCallNumber(s[0]);
            p.setTitle(s[1].trim());
            p.setAuthors(s[2].trim());
            p.setAbstractText(s[3].trim());
            p.setYear(Integer.parseInt(s[4]));
            p.setCitation(s[2].trim() + " (" + s[4] + "). " + s[1].trim() + ".");
            p.setDepartment(Department.STEM);
            p.setStatus(PaperStatus.APPROVED);
            p.setCatalogVisible(true);
            p.setSubmittedBy("seed");
            p.setSubmittedAt(LocalDateTime.now());
            p.setReviewedBy("seed");

            Set<Category> set = new HashSet<>();
            set.add(cats.get(0));
            p.setCategories(set);

            papers.save(p);
        }
        log.info("Seeded {} sample papers", papers.count());
    }
}