package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;
import java.util.*;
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
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
// Handling: Calls PaperReviewService. A Professor/Adviser only sees papers from their own department.
// Contains: Grid of PENDING papers in FIFO order, with review dialog: edit fields, view PDF, approve or reject.

@Route(value = "admin/submissions", layout = AdminLayout.class)
public class SubmissionsView extends VerticalLayout {

    private final PaperReviewService paperReviewService;
    private final SessionManager sessionAccountManager;

    private final Grid<Paper> pendingGrid = new Grid<>(Paper.class, false);
    private final Paragraph emptyMessage = new Paragraph("No pending submissions in the queue.");

    public SubmissionsView(
            PaperReviewService paperReviewService,
            SessionManager sessionAccountManager) {
        this.paperReviewService = paperReviewService;
        this.sessionAccountManager = sessionAccountManager;

        setSpacing(true);
        setPadding(true);

        add(new H2("Pending Submissions Queue"));

        configureGrid();
        refreshGrid();

        Button refreshButton = new Button("Refresh Queue", event -> refreshGrid());
        add(refreshButton, emptyMessage, pendingGrid);
    }

    private void configureGrid() {
        pendingGrid.addColumn(Paper::getCallNumber).setHeader("Call Number").setAutoWidth(true);
        pendingGrid.addColumn(Paper::getTitle).setHeader("Title").setFlexGrow(1);
        pendingGrid.addColumn(Paper::getAuthors).setHeader("Authors").setAutoWidth(true);
        pendingGrid.addColumn(Paper::getDepartment).setHeader("Department").setAutoWidth(true);
        pendingGrid.addColumn(Paper::getYear).setHeader("Year").setWidth("100px");
        pendingGrid.addColumn(Paper::getSubmittedBy).setHeader("Submitted By").setAutoWidth(true);
        pendingGrid.addColumn(Paper::getSubmittedAt).setHeader("Submitted At").setAutoWidth(true);

        pendingGrid.addComponentColumn(paper -> {
            Button approveBtn = new Button("Approve", event -> handleApprove(paper));
            approveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

            Button rejectBtn = new Button("Reject", event -> handleReject(paper));
            rejectBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(approveBtn, rejectBtn);
        }).setHeader("Actions").setAutoWidth(true);
    }

    private void handleApprove(Paper paper) {
        Optional<Admin> reviewer = sessionAccountManager.getActiveAdmin();
        if (reviewer == null) {
            showError("Sign in as an Admin to approve submissions.");
            return;
        }
        try {
            paperReviewService.approve(paper.getId(), reviewer.get());
            Notification.show("Approved \"" + paper.getTitle() + "\".", 3500, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleReject(Paper paper) {
        Optional<Admin> reviewer = sessionAccountManager.getActiveAdmin();
        if (reviewer == null) {
            showError("Sign in as an Admin to reject submissions.");
            return;
        }
        try {
            paperReviewService.reject(paper.getId(), reviewer.get());
            Notification.show("Rejected \"" + paper.getTitle() + "\".", 3500, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            refreshGrid();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private Admin resolveReviewerAdmin() {
        Object active = sessionAccountManager != null ? sessionAccountManager.getActive() : null;
        if (active instanceof Admin admin) {
            return admin;
        }
        return null;
    }

    private void refreshGrid() {
        Optional<Admin> activeAdmin = sessionAccountManager.getActiveAdmin();
        List<Paper> queue = (activeAdmin != null && activeAdmin.get().getAdminType() == AdminType.PROFESSOR_ADVISER
                && activeAdmin.get().getDepartment() != null)
                ? paperReviewService.pendingQueueForDepartment(activeAdmin.get().getDepartment())
                : paperReviewService.pendingQueue();

        pendingGrid.setItems(queue);
        emptyMessage.setVisible(queue.isEmpty());
    }

    private void showError(String message) {
        String text = (message == null || message.isBlank()) ? "Action failed." : message;
        Notification.show(text, 4000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
