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

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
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

@Route(value = "admin/dashboard", layout = AdminLayout.class)
public class DashboardView extends VerticalLayout {

    private static final String SORT_YEAR_ASC = "Ascending by Year";
    private static final String SORT_YEAR_DESC = "Descending by Year";
    private static final String SORT_AUTHOR_ASC = "Ascending by Author";
    private static final String SORT_AUTHOR_DESC = "Descending by Author";

    private final SessionManager sessionAccountManager;
    private final PaperService paperService;
    private final PaperReviewService paperReviewService;
    private final PaperSortService sortService;

    private final Paragraph publicCatalogCount = new Paragraph();
    private final Paragraph approvedCount = new Paragraph();
    private final Paragraph pendingCount = new Paragraph();
    private final Paragraph archivedCount = new Paragraph();

    private final TextField callNumberField = new TextField("Call Number");
    private final IntegerField yearFrom = new IntegerField("From Year");
    private final IntegerField yearTo = new IntegerField("To Year");
    private final ComboBox<Department> departmentBox = new ComboBox<>("Department");
    private final ComboBox<Category> categoryBox = new ComboBox<>("Category");
    private final ComboBox<String> sortOrderBox = new ComboBox<>("Sort Order");
    private final Button filterBtn = new Button("Filter");
    private final Button showAllBtn = new Button("Show All Papers");

    private final Grid<Paper> yearLookupGrid = new Grid<>(Paper.class, false);
    private final Paragraph emptyMessage = new Paragraph("No papers available to manage.");

    public DashboardView(
            SessionManager sessionAccountManager,
            PaperService paperService,
            PaperReviewService paperReviewService,
            CategoryService categoryService,
            PaperSortService sortService) {
        this.sessionAccountManager = sessionAccountManager;
        this.paperService = paperService;
        this.paperReviewService = paperReviewService;
        this.sortService = sortService;

        setSizeFull();
        setSpacing(true);
        setPadding(true);

        add(new H2("Dashboard"));

        HorizontalLayout statsRow = new HorizontalLayout(
                publicCatalogCount, approvedCount, pendingCount, archivedCount);
        statsRow.setSpacing(true);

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
        yearLookupGrid.setSizeFull();

        VerticalLayout gridColumn = new VerticalLayout(emptyMessage, yearLookupGrid);
        gridColumn.setPadding(false);
        gridColumn.setSizeFull();

        HorizontalLayout mainContent = new HorizontalLayout(filterPanel, gridColumn);
        mainContent.setWidthFull();
        mainContent.setHeightFull();
        mainContent.setAlignItems(Alignment.START);
        mainContent.setFlexGrow(1, gridColumn);

        add(statsRow, mainContent);

        filterBtn.addClickListener(event -> applyFilters());
        showAllBtn.addClickListener(event -> showAllPapers());

        refreshCounts();
        applyFilters();
    }

    private void configureGrid() {
        yearLookupGrid.addColumn(Paper::getCallNumber).setHeader("Call Number").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getTitle).setHeader("Title").setFlexGrow(1);
        yearLookupGrid.addColumn(Paper::getAuthors).setHeader("Authors").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getDepartment).setHeader("Department").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getYear).setHeader("Year").setWidth("100px");
        yearLookupGrid.addColumn(Paper::getStatus).setHeader("Status").setAutoWidth(true);

        yearLookupGrid.addComponentColumn(paper -> {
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

        Optional<Admin> admin = sessionAccountManager.getActiveAdmin();
        if (admin.isPresent() && admin.get().isLibrarian()) {
            yearLookupGrid.addComponentColumn(paper -> {
                HorizontalLayout actions = new HorizontalLayout();
                actions.setSpacing(true);

                if (paper.getStatus() == PaperStatus.ARCHIVED) {
                    Button unarchiveBtn = new Button("Unarchive", event -> handleUnarchive(paper));
                    unarchiveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
                    actions.add(unarchiveBtn);
                } else if (paper.getStatus() == PaperStatus.APPROVED) {
                    Button archiveBtn = new Button("Archive", event -> handleArchive(paper));
                    archiveBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
                    actions.add(archiveBtn);
                }
                return actions;
            }).setHeader("Archive Paper").setAutoWidth(true);
        }
    }

    private void showAllPapers() {
        callNumberField.clear();
        yearFrom.clear();
        yearTo.clear();
        departmentBox.clear();
        categoryBox.clear();

        List<Paper> sorted = sortPapers(paperService.findAll());
        yearLookupGrid.setItems(sorted);
        emptyMessage.setVisible(sorted.isEmpty());
    }

    private void applyFilters() {
        List<Paper> filtered;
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
            filtered = new ArrayList<>(paperService.findByYearRange(effectiveFrom, effectiveTo));
        } else {
            filtered = new ArrayList<>(paperService.findAll());
        }

        String callNumber = callNumberField.getValue();
        if (callNumber != null && !callNumber.isBlank()) {
            String needle = callNumber.trim().toLowerCase();
            filtered.removeIf(paper -> paper.getCallNumber() == null
                    || !paper.getCallNumber().toLowerCase().contains(needle));
        }

        Department selectedDepartment = departmentBox.getValue();
        if (selectedDepartment != null) {
            Set<Integer> allowedIds = paperService.findByDepartment(selectedDepartment).stream()
                    .map(Paper::getId)
                    .collect(Collectors.toSet());
            filtered.removeIf(paper -> !allowedIds.contains(paper.getId()));
        }

        Category selectedCategory = categoryBox.getValue();
        if (selectedCategory != null) {
            Set<Integer> allowedIds = paperService.findByCategory(selectedCategory).stream()
                    .map(Paper::getId)
                    .collect(Collectors.toSet());
            filtered.removeIf(paper -> !allowedIds.contains(paper.getId()));
        }

        List<Paper> sorted = sortPapers(filtered);
        yearLookupGrid.setItems(sorted);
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

    private void handleArchive(Paper paper) {
        Optional<Admin> librarian = sessionAccountManager.getActiveAdmin();
        if (librarian.isEmpty()) {
            return;
        }
        try {
            paperReviewService.archive(paper.getId(), librarian.get());
            showSuccess("Archived \"" + paper.getTitle() + "\".");
            refreshCounts();
            applyFilters();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUnarchive(Paper paper) {
        Optional<Admin> librarian = sessionAccountManager.getActiveAdmin();
        if (librarian.isEmpty()) {
            return;
        }
        try {
            paperReviewService.unarchive(paper.getId(), librarian.get());
            showSuccess("\"" + paper.getTitle() + "\" is now unarchived and public.");
            refreshCounts();
            applyFilters();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshCounts() {
        int publicTotal = paperService.findPublicCatalog().size();
        int approvedTotal = paperService.findApproved().size();
        List<Paper> all = paperService.findAll();

        long pendingTotal = all.stream()
                .filter(p -> p.getStatus() == PaperStatus.PENDING)
                .count();
        long archivedTotal = all.stream()
                .filter(p -> p.getStatus() == PaperStatus.ARCHIVED)
                .count();

        publicCatalogCount.setText("Public Catalog: " + publicTotal);
        approvedCount.setText("Approved & Visible: " + approvedTotal);
        pendingCount.setText("Pending Review: " + pendingTotal);
        archivedCount.setText("Archived: " + archivedTotal);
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