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

        Button allManageableBtn = new Button("Approved & Archived", event -> {
            showArchivedOnly = false;
            refreshGrid();
        });
        Button archivedOnlyBtn = new Button("Archived Only", event -> {
            showArchivedOnly = true;
            refreshGrid();
        });
        Button refreshBtn = new Button("Refresh", event -> refreshGrid());

        HorizontalLayout filterBar = new HorizontalLayout(allManageableBtn, archivedOnlyBtn, refreshBtn);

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
//        catalogGrid.addColumn(Paper::getStatus).setHeader("Status").setAutoWidth(true);

        Optional<Admin> admin = sessionAccountManager.getActiveAdmin();
        if (admin.get().isLibrarian()){
            catalogGrid.addComponentColumn(paper -> {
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

            //will hide this for now bc it doesnt work
//            catalogGrid.addComponentColumn(paper -> {
//                HorizontalLayout actions = new HorizontalLayout();
//                actions.setSpacing(true);
//
//                if (paper.isCatalogVisible()) {
//                    Button hideBtn = new Button("Hide Paper", event -> handleHide(paper));
//                    hideBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
//                    actions.add(hideBtn);
//                } else if (!(paper.isCatalogVisible())) {
//                    Button showBtn = new Button("Show Paper", event -> handleShow(paper));
//                    showBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
//                    actions.add(showBtn);
//                }
//                return actions;
//            }).setHeader("Paper Visibility").setAutoWidth(true);
        }
    }

    private void handleShow(Paper paper){
        Admin librarian = resolveLibrarian();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.setCatalogVisible(paper.getId(),librarian,true);
            showSuccess("PDF of" + paper.getTitle() + "\" is now accessible");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleHide(Paper paper){
        Admin librarian = resolveLibrarian();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.setCatalogVisible(paper.getId(),librarian,false);
            showSuccess("PDF of" + paper.getTitle() + "\" is now unaccessible");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleArchive(Paper paper) {
        Admin librarian = resolveLibrarian();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.archive(paper.getId(), librarian);
            showSuccess("Archived \"" + paper.getTitle() + "\".");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUnarchive(Paper paper) {
        Admin librarian = resolveLibrarian();
        if (librarian == null) {
            return;
        }
        try {
            paperReviewService.unarchive(paper.getId(), librarian);
            showSuccess(paper.getTitle() + "\" is now unarchived and public");
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private Admin resolveLibrarian() {
        Optional<Admin> admin = sessionAccountManager.getActiveAdmin();
        if (admin.get().getAdminType() != AdminType.LIBRARIAN) {
            showError("Only a Librarian can perform archive actions.");
            return null;
        }
        return admin.get();
    }

    private void refreshGrid() {
        List<Paper> items = paperService.findAll().stream()
                .filter(p -> showArchivedOnly
                        ? p.getStatus() == PaperStatus.ARCHIVED
                        : (p.getStatus() == PaperStatus.APPROVED || p.getStatus() == PaperStatus.ARCHIVED))
                .toList();
        catalogGrid.setItems(items);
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
}