package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls PaperSearchService for keywords and PaperSortService for ordering. Use pagination or lazy loading if there are many papers.
// Contains: Search bar, sort dropdown, category and year filters, a grid of PaperCard.

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.SearchResult;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CategoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperSearchService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperSortService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.PaperCard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.SearchBar;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;

/**
 * BrowseView: the search page (localhost:8080/browse).
 * The user types keywords and sees matching papers, best match first.
 * (Filtering and sorting are Member 2's part and are not here yet.)
 *
 * How a search works (this page only shows the results, it does not rank anything):
 *   1. The user types keywords in the SearchBar, which runs search() below.
 *   2. search() calls PaperSearchService.search(keywords).
 *   3. PaperSearchService asks Bm25Scorer to rank the papers.
 *   4. Bm25Scorer uses InvertedIndex: tokenize() cleans the keywords (lowercase,
 *      removes stop words like "the" and "of"), then postings(word) gives the
 *      papers that contain each word. BM25 turns that into a score, and a
 *      PriorityQueue keeps only the top 50.
 *   5. PaperSearchService returns the papers best match first, and we show a
 *      PaperCard for each one.
 *
 * Good to know:
 *   - The index is built once when the app starts (PaperSearchService.rebuildIndex),
 *     so if there are no public papers at startup, every search says "No papers found."
 *   - A paper approved later only becomes searchable if the approval code calls
 *     searchService.refreshPaper(paper).
 *   - Searching only stop words (for example "the of") finds nothing,
 *     because those words are removed before matching.
 */
@Route(value = "browse", layout = MainLayout.class)
@PageTitle("Browse | The Possibilities")
public class BrowseView extends VerticalLayout implements BeforeEnterObserver {
    private final PaperSearchService searchService;                 // does the real searching
    private final PaperSortService sortService;
    private final PaperService paperService;
    private final SearchBar searchBar = new SearchBar(this::search); // runs search() when used
    private final Span resultCount = new Span();                    // "3 paper(s) found"
    private final VerticalLayout results = new VerticalLayout();    // the list of PaperCards

    IntegerField yearFrom = new IntegerField("From Year");
    IntegerField yearTo = new IntegerField("To Year");
    ComboBox<Department> departmentBox = new ComboBox<>("Department");
    ComboBox<Category> categoryBox = new ComboBox<>("Category");
    ComboBox<String> directionBox = new ComboBox<>(" ");
    Button filterBtn = new Button("Filter");
    Button showAllBtn = new Button("Show All Papers");


    public BrowseView(PaperSearchService searchService, CategoryService categoryService, PaperSortService sortService, PaperService paperService) {
        this.searchService = searchService;
        this.sortService = sortService;
        this.paperService = paperService;
        results.setPadding(false);
        add(Theme.title("Browse Papers"), searchBar);
        add(Theme.title("Filters"));
        HorizontalLayout filterBar = new HorizontalLayout(
                yearFrom, yearTo, departmentBox, categoryBox, directionBox, filterBtn, showAllBtn
        );
        add(filterBar, resultCount, results);
        departmentBox.setItems(Department.values());
        categoryBox.setItems(categoryService.list());
        categoryBox.setItemLabelGenerator(Category::getName);
        directionBox.setItems("Ascending","Descending");
        directionBox.setValue("Ascending");
        showPrompt();

        filterBtn.addClickListener(e -> applyFilters());
        showAllBtn.addClickListener(e -> showAll());
//        departmentBox.addValueChangeListener(e -> applyFilters());
    }

    private void showAll() {
        showResults(paperService.findPublicCatalog());
    }

    private void applyFilters() {
        boolean directionValue = !"Descending".equals(directionBox.getValue());

        List<Paper> filteredPapers;
        Integer fromYear = yearFrom.getValue();
        Integer toYear = yearTo.getValue();

        if (fromYear != null || toYear != null) {
            int effectiveFrom = fromYear != null ? fromYear : 1990;
            int effectiveTo = toYear != null ? toYear : LocalDate.now().getYear();
            if (effectiveFrom > effectiveTo) {
                int temp = effectiveFrom;
                effectiveFrom = effectiveTo;
                effectiveTo = temp;
            }
            filteredPapers = new ArrayList<>(paperService.findByYearRange(effectiveFrom, effectiveTo));
        } else {
            filteredPapers = new ArrayList<>(paperService.findPublicCatalog());
        }

        Department selectedDepartment = departmentBox.getValue();
        if (selectedDepartment != null) {
            Set<Integer> allowedIds = paperService.findByDepartment(selectedDepartment).stream()
                    .map(Paper::getId)
                    .collect(Collectors.toSet());
            filteredPapers.removeIf(paper -> !allowedIds.contains(paper.getId()));
        }

        Category selectedCategory = categoryBox.getValue();
        if (selectedCategory != null) {
            Set<Integer> allowedIds = paperService.findByCategory(selectedCategory).stream()
                    .map(Paper::getId)
                    .collect(Collectors.toSet());
            filteredPapers.removeIf(paper -> !allowedIds.contains(paper.getId()));
        }

        List<Paper> sortedPapers = sortService.sort(filteredPapers, "year", directionValue);
        showResults(sortedPapers);
    }

    /**
     * Runs every time the page opens.
     * If we came from the Home search, the address has ?q=keywords, so we search right away.
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getParameters().getOrDefault("q", List.of())
                .stream().findFirst().ifPresent(q -> {
                    searchBar.setValue(q);
                    search(q);
                });
    }

    // Ask the search service, then show only the papers (we drop the scores)
    private void search(String keywords) {
        // PaperSearchService uses InvertedIndex + Bm25Scorer and returns the
        // results already ordered by BM25 score (best match first), so we keep that order
        List<Paper> papers = searchService.search(keywords).stream()
                .map(SearchResult::getPaper)
                .toList();
        showResults(papers);
    }


    // Message shown before the user has searched
    private void showPrompt() {
        resultCount.setText("");
        results.removeAll();
        results.add(Theme.emptyMessage("Enter keywords above to search papers."));
    }

    // Shows the count and one PaperCard per paper (or "No papers found.")
    private void showResults(List<Paper> papers) {
        results.removeAll();
        resultCount.setText(papers.size() + " paper(s) found");
        if (papers.isEmpty()) {
            results.add(Theme.emptyMessage("No papers found."));
        } else {
            papers.forEach(p -> results.add(new PaperCard(p)));
        }
    }
}