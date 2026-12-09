package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import java.util.List;
import java.util.Optional;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PdfViewerView;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PdfViewerViewAdmin;

// Handling: Reads from the services only. No business logic.
// Contains: Counts of pending, approved and archived papers, newest registrations, recent submissions.

@Route(value = "admin/dashboard", layout = AdminLayout.class)
public class DashboardView extends VerticalLayout {
    private final SessionManager sessionAccountManager;
    private final PaperService paperService;
    private final PaperReviewService paperReviewService;

    private final Paragraph publicCatalogCount = new Paragraph();
    private final Paragraph approvedCount = new Paragraph();
    private final Paragraph pendingCount = new Paragraph();
    private final Paragraph archivedCount = new Paragraph();

    private final IntegerField fromYearField = new IntegerField("From Year");
    private final IntegerField toYearField = new IntegerField("To Year");
    private final TextField callNumberField = new TextField("Call Number");
    private final Grid<Paper> yearLookupGrid = new Grid<>(Paper.class, false);
    private final Button openPdf = Theme.button("Open PDF");

    private final Paragraph emptyMessage = new Paragraph("No papers available to manage.");
    private boolean showArchivedOnly = false;

    public DashboardView(SessionManager sessionAccountManager, PaperService paperService, PaperReviewService paperReviewService) {
        this.sessionAccountManager = sessionAccountManager;
        this.paperService = paperService;
        this.paperReviewService = paperReviewService;

        setSpacing(true);
        setPadding(true);

        add(new H2("Dashboard"));

        HorizontalLayout statsRow = new HorizontalLayout(
                publicCatalogCount, approvedCount, pendingCount, archivedCount);
        statsRow.setSpacing(true);

        int currentYear = LocalDate.now().getYear();
        fromYearField.setValue(2020);
        fromYearField.setMin(1990);
        fromYearField.setMax(currentYear);

        toYearField.setValue(currentYear);
        toYearField.setMin(1990);
        toYearField.setMax(currentYear);

        Button searchRangeButton = new Button("Search Year Range", event -> loadYearRange());
        Button showPublicButton = new Button("Show Public Catalog/Refresh", event ->
                yearLookupGrid.setItems(paperService.findPublicCatalog()));
//        Button refreshButton = new Button("Refresh", event -> {
//            refreshCounts();
//            loadYearRange();
//        });

        HorizontalLayout filterRow = new HorizontalLayout(
                fromYearField, toYearField, searchRangeButton, showPublicButton);
        filterRow.setAlignItems(Alignment.BASELINE);

        callNumberField.setPlaceholder("e.g. SHS-STEM-2025-0007");
        callNumberField.setClearButtonVisible(true);
        Button searchCallNumberButton = new Button("Search Call Number", event -> searchByCallNumber());

        HorizontalLayout callNumberRow = new HorizontalLayout(
                callNumberField, searchCallNumberButton);
        callNumberRow.setAlignItems(Alignment.BASELINE);

        configureGrid();
        loadYearRange();
        refreshCounts();
        refreshGrid();

        add(statsRow, filterRow, callNumberRow, yearLookupGrid);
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
        if (admin.get().isLibrarian()){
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

    private void handleArchive(Paper paper) {
        Optional<Admin> librarian = sessionAccountManager.getActiveAdmin();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.archive(paper.getId(), librarian.get());
            showSuccess("Archived \"" + paper.getTitle() + "\".");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUnarchive(Paper paper) {
        Optional<Admin> librarian = sessionAccountManager.getActiveAdmin();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.unarchive(paper.getId(), librarian.get());
            showSuccess(paper.getTitle() + "\" is now unarchived and public");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshGrid() {
        List<Paper> items = paperService.findAll().stream()
                .filter(p -> showArchivedOnly
                        ? p.getStatus() == PaperStatus.ARCHIVED
                        : (p.getStatus() == PaperStatus.APPROVED || p.getStatus() == PaperStatus.ARCHIVED))
                .toList();
        yearLookupGrid.setItems(items);
        emptyMessage.setVisible(items.isEmpty());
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
//        approvedCount.setText("Approved & Visible: " + approvedTotal);
        pendingCount.setText("Pending Review: " + pendingTotal);
        archivedCount.setText("Archived: " + archivedTotal);
    }

    private void loadYearRange() {
        Integer from = fromYearField.getValue();
        Integer to = toYearField.getValue();
        int startYear = from != null ? from : 1990;
        int endYear = to != null ? to : LocalDate.now().getYear();
        if (startYear > endYear) {
            int temp = startYear;
            startYear = endYear;
            endYear = temp;
        }

        List<Paper> matches = paperService.findByYearRange(startYear, endYear);
        yearLookupGrid.setItems(matches);
    }

    private void searchByCallNumber() {
        String query = callNumberField.getValue();
        if (query == null || query.isBlank()) {
            Notification.show("Enter a call number to search.");
            return;
        }

        Optional<Paper> match = paperService.findPublicByCallNumber(query.trim());
        if (match.isPresent()) {
            yearLookupGrid.setItems(List.of(match.get()));
        } else {
            yearLookupGrid.setItems(List.of());
            Notification.show("No public paper found with call number: " + query.trim());
        }
    }
}