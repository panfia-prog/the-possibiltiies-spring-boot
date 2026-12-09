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
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.Optional;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PdfViewerViewAdmin;
// Handling: Calls PaperReviewService.archive and unarchive. Librarian only.
// Contains: Grid of approved and archived papers with archive, unarchive and catalog visibility toggle.

@Route(value = "admin/archive", layout = AdminLayout.class)
public class ArchiveView extends VerticalLayout {

    private final PaperReviewService paperReviewService;
    private final PaperService paperService;
    private final SessionManager sessionAccountManager;

    private final Grid<Paper> catalogGrid = new Grid<>(Paper.class, false);
    private final Paragraph emptyMessage = new Paragraph("No papers available to manage.");

    private boolean showArchivedOnly = false;

    public ArchiveView(
            PaperReviewService paperReviewService,
            PaperService paperService,
            SessionManager sessionAccountManager) {
        this.paperReviewService = paperReviewService;
        this.paperService = paperService;
        this.sessionAccountManager = sessionAccountManager;

        setSpacing(true);
        setPadding(true);

        add(new H2("Archive"));
        Button refreshBtn = new Button("Refresh", event -> refreshGrid());

        HorizontalLayout filterBar = new HorizontalLayout(refreshBtn);

        configureGrid();
        refreshGrid();

        add(filterBar, emptyMessage, catalogGrid);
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

    private void refreshGrid() {
        List<Paper> items = paperService.findAll().stream()
                .filter(p -> p.getStatus() == PaperStatus.ARCHIVED)
                .toList();
        catalogGrid.setItems(items);
        emptyMessage.setVisible(items.isEmpty());
    }

}