package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls PaperSearchService for keywords and PaperSortService for ordering. Use pagination or lazy loading if there are many papers.
// Contains: Search bar, sort dropdown, category and year filters, a grid of PaperCard.

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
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

@Route(value = "browse", layout = MainLayout.class)
@PageTitle("Browse | The Possibilities")
public class BrowseView extends VerticalLayout implements BeforeEnterObserver {
    private static final String SORT_YEAR_ASC = "Ascending by Year";
    private static final String SORT_YEAR_DESC = "Descending by Year";
    private static final String SORT_AUTHOR_ASC = "Ascending by Author";
    private static final String SORT_AUTHOR_DESC = "Descending by Author";

    private final PaperSearchService searchService;
    private final PaperSortService sortService;
    private final PaperService paperService;
    private final SearchBar searchBar = new SearchBar(this::search);
    private final Span resultCount = new Span();
    private final VerticalLayout results = new VerticalLayout();

    TextField callNumberField = new TextField("Call Number");
    IntegerField yearFrom = new IntegerField("From Year");
    IntegerField yearTo = new IntegerField("To Year");
    ComboBox<Department> departmentBox = new ComboBox<>("Department");
    ComboBox<Category> categoryBox = new ComboBox<>("Category");
    ComboBox<String> sortOrderBox = new ComboBox<>("Sort Order");
    Button filterBtn = new Button("Filter");
    Button showAllBtn = new Button("Show All Papers");

    public BrowseView(PaperSearchService searchService, CategoryService categoryService,
                      PaperSortService sortService, PaperService paperService) {
        this.searchService = searchService;
        this.sortService = sortService;
        this.paperService = paperService;

        setSizeFull();
        results.setPadding(false);
        results.setWidthFull();
        searchBar.setWidthFull();

        callNumberField.setPlaceholder("e.g. SHS-STEM-2026-007");
        callNumberField.setClearButtonVisible(true);
        departmentBox.setItems(Department.STEM, Department.ABM, Department.GAS, Department.HUMSS, Department.ICT);
        departmentBox.setClearButtonVisible(true);

        categoryBox.setItems(categoryService.list());
        categoryBox.setItemLabelGenerator(Category::getName);
        categoryBox.setClearButtonVisible(true);

        sortOrderBox.setItems(
                SORT_YEAR_ASC,
                SORT_YEAR_DESC,
                SORT_AUTHOR_ASC,
                SORT_AUTHOR_DESC
        );
        sortOrderBox.setValue(SORT_YEAR_ASC);

        filterBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        callNumberField.setWidthFull();
        yearFrom.setWidthFull();
        yearTo.setWidthFull();
        departmentBox.setWidthFull();
        categoryBox.setWidthFull();
        sortOrderBox.setWidthFull();
        filterBtn.setWidthFull();
        showAllBtn.setWidthFull();

        VerticalLayout filterPanel = new VerticalLayout(
                Theme.title("Filters"),
                callNumberField,
                yearFrom,
                yearTo,
                departmentBox,
                categoryBox,
                sortOrderBox,
                filterBtn,
                showAllBtn
        );
        filterPanel.setWidth("280px");
        filterPanel.setMinWidth("260px");
        filterPanel.setPadding(true);
        filterPanel.setSpacing(true);
        filterPanel.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)");

        VerticalLayout resultsColumn = new VerticalLayout(resultCount, results);
        resultsColumn.setPadding(false);
        resultsColumn.setWidthFull();

        HorizontalLayout mainContent = new HorizontalLayout(filterPanel, resultsColumn);
        mainContent.setWidthFull();
        mainContent.setAlignItems(Alignment.START);
        mainContent.setFlexGrow(1, resultsColumn);

        add(Theme.title("Browse Papers"), searchBar, mainContent);
        showPrompt();

        filterBtn.addClickListener(e -> applyFilters());
        showAllBtn.addClickListener(e -> showAll());
    }

    private void showAll() {
        List<Paper> sorted = sortPapers(paperService.findPublicCatalog());
        showResults(sorted);
    }

    private void applyFilters() {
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

        String callNumber = callNumberField.getValue();
        if (callNumber != null && !callNumber.isBlank()) {
            Optional<Paper> matched = paperService.findPublicByCallNumber(callNumber.trim());
            Set<Integer> allowedIds = matched.map(p -> Set.of(p.getId())).orElseGet(Set::of);
            filteredPapers.removeIf(paper -> !allowedIds.contains(paper.getId()));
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

        showResults(sortPapers(filteredPapers));
    }

    private List<Paper> sortPapers(List<Paper> papers) {
        String selectedSort = sortOrderBox.getValue();
        if (SORT_YEAR_DESC.equals(selectedSort)) {
            return sortService.sort(papers, "year", false);
        }
        if (SORT_AUTHOR_ASC.equals(selectedSort)) {
            return sortService.sort(papers, "author", true);
        }
        if (SORT_AUTHOR_DESC.equals(selectedSort)) {
            return sortService.sort(papers, "author", false);
        }
        return sortService.sort(papers, "year", true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getParameters().getOrDefault("q", List.of())
                .stream().findFirst().ifPresent(q -> {
                    searchBar.setValue(q);
                    search(q);
                });
    }

    private void search(String keywords) {
        List<Paper> papers = searchService.search(keywords).stream()
                .map(SearchResult::getPaper)
                .toList();
        showResults(papers);
    }

    private void showPrompt() {
        resultCount.setText("");
        results.removeAll();
        results.add(Theme.emptyMessage("Enter keywords above to search papers."));
    }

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