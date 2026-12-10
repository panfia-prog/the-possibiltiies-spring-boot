package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;


import org.springframework.security.crypto.password.PasswordEncoder;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.CategoryRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.UserRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Data Initializer
// for seeding sample papers and a sample student account upon running
// Data Structures Used: List, Array

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categories;
    private final PaperRepository papers;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final PaperService paperService;

    private final FileStorageService fileStorageService;

    public DataInitializer(CategoryRepository categories, PaperRepository papers, UserRepository users, PasswordEncoder encoder, FileStorageService fileStorageService, PaperService paperService) {
        this.categories = categories;
        this.papers = papers;
        this.users = users;
        this.encoder = encoder;
        this.fileStorageService = fileStorageService;
        this.paperService = paperService;
    }

    @Override
    public void run(String... args) {
        seedCategories();
        seedSamplePapers();
        seedSampleAccounts();
        paperService.buildYearTree();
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

// {call number, title, authors, abstract, year, pdfFileName}
        String[][] samples = {
                {"SHS-STEM-2025-001",
                        "Analyzing the Theoretical and Measured Resistance of a Potentiometer in a Series Circuit",
                        "Pelayo, Raya, Tomas, Torralba",
                        "This study aimed to determine the accuracy of the theoretical resistance by comparing the percent difference between it and the actual resistance.",
                        "2025",
                        "1TheoryActualPotentiometer.pdf"},
                {"SHS-STEM-2024-002",
                        "Correlation of Global Temperatures and Typhoons in the Philippines",
                        "Costa, Cruz, Tomas, Torralba",
                        "This study aimed to find the correlation between the frequency and average peak intensity of typhoons with the global temperature anomaly.",
                        "2024",
                        "2CorrelationStudy.pdf"},
                {"SHS-STEM-2023-003",
                        "Sustained Operating Tracked Environment Resistant Incident Automaton (SOTERIA): A Search-Focused Amphibious Robot for Flood Disasters",
                        "Tomas, Cruz, Torralba",
                        "The prototype smoothly traverses through dirt and a mix of dirt and gravel but struggles with obstacles.",
                        "2023",
                        "3SOTERIA.pdf"},
                {"SHS-STEM-2026-004",
                        "Analyzing Solutions with a DIY 3D-Printed Spectrometer Utilizing LEDs and a Python-based Analysis Software",
                        "Raya, Tomas",
                        "This study aimed to design and construct a low-cost DIY spectrometer with a 3D-printed housing utilizing an ESP32-CAM, DVD diffraction grating, and different colored LEDs.",
                        "2026",
                        "4ESPecotrometer.pdf"},
                {"SHS-STEM-2026-005",
                        "GRAPH THEORY AND NETWORK FLOW IN AUTONOMOUS VEHICLE FLEET ROUTING: AN ANALYTICAL STUDY OF SHORTEST-PATH ALGORITHMS AND MAX-FLOW MODELS IN DYNAMIC URBAN TRAFFIC SYSTEMS",
                        "Almera, Padiernos, Salo",
                        "The paper studies how the routing of autonomous vehicle (AV) fleets can be supported by graph theory and network flow in dynamic urban traffic.",
                        "2026",
                        "5GraphTheory.pdf"},
                {"SHS-STEM-2026-006",
                        "THE POSSIBILITIES: DEVELOPMENT OF AN EASY-ACCESS ONLINE REPOSITORY OF RESEARCH PAPERS OF DE LA SALLE  UNIVERSITY - DASMARIÑAS HIGH SCHOOL STUDENTS",
                        "Maglabe, Obille, Predonio, Rico, Salo",
                        "The study sought to enhance the research processes and management within De La Salle University - Dasmarinas High School, which is currently based on the traditional and conventional management of research papers. ",
                        "2025",
                        "6ThePossibilities.pdf"},
                {"SHS-STEM-2026-007",
                        "DIAMONDS UNDER PRESSURE: UNDERSTANDING STUDENT WELL-BEING AND DISCIPLINE IN A HIGH-PRESSURE ENVIRONMENT",
                        "Divinagracia, Ines, Mendoza, Valdez, Delmo, Gardoce, Gonzalez",
                        "Students under high-pressure environments often encounter challenges not only with their academic performance in school but also with their well-being and discipline taking a toll on their physical, mental, and emotional health that affects their daily behavior and outlook. To address this, the researchers conducted a study through narrative analysis, pinpointing the students’ perspectives and experiences on their moods, behavior, and stress levels under high-pressure environments. ",
                        "2025",
                        "7Diamonds.pdf"}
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
            p.setPdfPath("researchpaperstorage/"+s[5]);
            String callNumber = s[0];
            String pdfFileName = s[5];
            String resourcePath = "researchpaperstorage/" + pdfFileName;
            try (InputStream pdfStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
                if (pdfStream != null) {
                    byte[] bytes = pdfStream.readAllBytes();
                    String storedPath = fileStorageService.save(
                            callNumber,
                            pdfFileName,
                            "application/pdf",
                            bytes.length,
                            new ByteArrayInputStream(bytes)
                    );
                    p.setPdfPath(storedPath);
                } else {
                    log.warn("Seed PDF not found on classpath: {}", resourcePath);
                }
            } catch (IOException ex) {
                log.warn("Failed to seed PDF for {}: {}", s[0], ex.getMessage());
            }

            Set<Category> set = new HashSet<>();
            set.add(cats.get(0));
            p.setCategories(set);

            papers.save(p);
        }
        log.info("Seeded {} sample papers", papers.count());
    }

    private void seedSampleAccounts(){
        Student student = new Student("firstName","lastName","student@dlsu.edu.ph",encoder.encode("DLSU2026"),"12537195",Department.STEM);
        users.save(student);
    }
}