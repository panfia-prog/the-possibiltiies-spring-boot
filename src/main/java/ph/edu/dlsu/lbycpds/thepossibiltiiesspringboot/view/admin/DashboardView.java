package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;

// Handling: Reads from the services only. No business logic.
// Contains: Counts of pending, approved and archived papers, newest registrations, recent submissions.

@Route(value = "admin/dashboard", layout = AdminLayout.class)
public class DashboardView extends VerticalLayout {

    private final PaperService paperService;

    private final Paragraph publicCatalogCount = new Paragraph();
    private final Paragraph approvedCount = new Paragraph();
    private final Paragraph pendingCount = new Paragraph();
    private final Paragraph archivedCount = new Paragraph();

    private final IntegerField fromYearField = new IntegerField("From Year");
    private final IntegerField toYearField = new IntegerField("To Year");
    private final TextField callNumberField = new TextField("Call Number");
    private final Grid<Paper> yearLookupGrid = new Grid<>(Paper.class, false);

    public DashboardView(PaperService paperService) {
        this.paperService = paperService;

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

        add(statsRow, filterRow, callNumberRow, yearLookupGrid);
    }

    private void configureGrid() {
        yearLookupGrid.addColumn(Paper::getCallNumber).setHeader("Call Number").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getTitle).setHeader("Title").setFlexGrow(1);
        yearLookupGrid.addColumn(Paper::getAuthors).setHeader("Authors").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getDepartment).setHeader("Department").setAutoWidth(true);
        yearLookupGrid.addColumn(Paper::getYear).setHeader("Year").setWidth("100px");
        yearLookupGrid.addColumn(Paper::getStatus).setHeader("Status").setAutoWidth(true);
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