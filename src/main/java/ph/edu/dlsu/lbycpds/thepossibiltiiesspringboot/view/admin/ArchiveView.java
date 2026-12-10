package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CategoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperSortService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PdfViewerViewAdmin;

@Route(value = "admin/archive", layout = AdminLayout.class)
public class ArchiveView extends VerticalLayout {

    private static final String SORT_YEAR_ASC = "Ascending by Year";
    private static final String SORT_YEAR_DESC = "Descending by Year";
    private static final String SORT_AUTHOR_ASC = "Ascending by Author";
    private static final String SORT_AUTHOR_DESC = "Descending by Author";

    private final PaperReviewService paperReviewService;
    private final PaperService paperService;
    private final SessionManager sessionAccountManager;
    private final PaperSortService sortService;

    private final Grid<Paper> catalogGrid = new Grid<>(Paper.class, false);
    private final Paragraph emptyMessage = new Paragraph("No papers available to manage.");

    private final TextField callNumberField = new TextField("Call Number");
    private final IntegerField yearFrom = new IntegerField("From Year");
    private final IntegerField yearTo = new IntegerField("To Year");
    private final ComboBox<Department> departmentBox = new ComboBox<>("Department");
    private final ComboBox<Category> categoryBox = new ComboBox<>("Category");
    private final ComboBox<String> sortOrderBox = new ComboBox<>("Sort Order");
    private final Button filterBtn = new Button("Filter");
    private final Button showAllBtn = new Button("Show All Papers");

    public ArchiveView(
            PaperReviewService paperReviewService,
            PaperService paperService,
            SessionManager sessionAccountManager,
            CategoryService categoryService,
            PaperSortService sortService) {
        this.paperReviewService = paperReviewService;
        this.paperService = paperService;
        this.sessionAccountManager = sessionAccountManager;
        this.sortService = sortService;

        setSizeFull();
        setSpacing(true);
        setPadding(true);

        Button refreshBtn = new Button("Refresh", event -> applyFilters());
        HorizontalLayout headerRow = new HorizontalLayout(new H2("Archive"), refreshBtn);
        headerRow.setWidthFull();
        headerRow.setAlignItems(Alignment.CENTER);
        headerRow.setJustifyContentMode(JustifyContentMode.BETWEEN);

        callNumberField.setPlaceholder("e.g. SHS-STEM-2025-0007");
        callNumberField.setClearButtonVisible(true);

        List<Department> selectableDepartments = Arrays.stream(Department.values())
                .filter(dept -> dept != Department.LIBRARIAN)
                .toList();
        departmentBox.setItems(selectableDepartments);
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
                new Paragraph("Filters"),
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

        configureGrid();
        catalogGrid.setSizeFull();

        VerticalLayout gridColumn = new VerticalLayout(emptyMessage, catalogGrid);
        gridColumn.setPadding(false);
        gridColumn.setSizeFull();

        HorizontalLayout mainContent = new HorizontalLayout(filterPanel, gridColumn);
        mainContent.setWidthFull();
        mainContent.setHeightFull();
        mainContent.setAlignItems(Alignment.START);
        mainContent.setFlexGrow(1, gridColumn);

        add(headerRow, mainContent);

        filterBtn.addClickListener(event -> applyFilters());
        showAllBtn.addClickListener(event -> applyFilters());

        applyFilters();
    }

    private void configureGrid() {
        catalogGrid.addColumn(Paper::getCallNumber).setHeader("Call Number").setAutoWidth(true);
        catalogGrid.addColumn(Paper::getTitle).setHeader("Title").setFlexGrow(1);
        catalogGrid.addColumn(Paper::getAuthors).setHeader("Authors").setAutoWidth(true);
        catalogGrid.addColumn(Paper::getDepartment).setHeader("Department").setAutoWidth(true);
        catalogGrid.addColumn(Paper::getYear).setHeader("Year").setWidth("100px");
        catalogGrid.addComponentColumn(paper -> {
            Button openPdf = new Button("View PDF");
            openPdf.addClickListener(event -> {
                if (paper != null && paper.getCallNumber() != null && !paper.getCallNumber().isBlank()) {
                    getUI().ifPresent(ui -> ui.navigate(PdfViewerViewAdmin.class, paper.getCallNumber()));
                } else if (paper != null) {
                    getUI().ifPresent(ui -> ui.navigate(PdfViewerViewAdmin.class, String.valueOf(paper.getId())));
                }
            });
            return openPdf;
        }).setHeader("View Paper").setAutoWidth(true);
    }

    private void applyFilters() {
        List<Paper> filtered = new ArrayList<>(paperService.findAll().stream()
                .filter(p -> p.getStatus() == PaperStatus.ARCHIVED)
                .toList());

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
            final int minYear = effectiveFrom;
            final int maxYear = effectiveTo;
            filtered.removeIf(paper -> paper.getYear() < minYear || paper.getYear() > maxYear);
        }

        String callNumber = callNumberField.getValue();
        if (callNumber != null && !callNumber.isBlank()) {
            String needle = callNumber.trim().toLowerCase();
            filtered.removeIf(paper -> paper.getCallNumber() == null
                    || !paper.getCallNumber().toLowerCase().contains(needle));
        }

        Department selectedDepartment = departmentBox.getValue();
        if (selectedDepartment != null) {
            filtered.removeIf(paper -> paper.getDepartment() != selectedDepartment);
        }

        Category selectedCategory = categoryBox.getValue();
        if (selectedCategory != null) {
            filtered.removeIf(paper -> {
                Set<Category> cats = paper.getCategories();
                return cats == null || !cats.contains(selectedCategory);
            });
        }

        List<Paper> sorted = sortPapers(filtered);
        catalogGrid.setItems(sorted);
        emptyMessage.setVisible(sorted.isEmpty());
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

    private void showSuccess(String message) {
        Notification.show(message, 3500, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        String text = (message == null || message.isBlank()) ? "Action failed." : message;
        Notification.show(text, 4000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}