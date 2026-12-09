package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.InMemoryUploadHandler;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.AdminType;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Comment;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CommentService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PdfViewerViewAdmin;
// Handling: Calls PaperReviewService and CommentService. A Professor/Adviser only sees papers from their own department.
// Contains: Grid of PENDING papers in FIFO order, with review dialog: comment note + PDF upload linked to Paper, approve or reject.

@Route(value = "admin/submissions", layout = AdminLayout.class)
public class SubmissionsView extends VerticalLayout {

    private final PaperReviewService paperReviewService;
    private final CommentService commentService;
    private final SessionManager sessionAccountManager;

    private final Grid<Paper> pendingGrid = new Grid<>(Paper.class, false);
    private final Paragraph emptyMessage = new Paragraph("No pending submissions in the queue.");

    public SubmissionsView(
            PaperReviewService paperReviewService,
            CommentService commentService,
            SessionManager sessionAccountManager) {
        this.paperReviewService = paperReviewService;
        this.commentService = commentService;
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
        pendingGrid.addComponentColumn(paper -> {
            Button reviewBtn = new Button("Review / Comment PDF", event -> openReviewDialog(paper));
            reviewBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

            Button approveBtn = new Button("Approve", event -> handleApprove(paper));
            approveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

            Button rejectBtn = new Button("Reject", event -> handleReject(paper));
            rejectBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(reviewBtn, approveBtn, rejectBtn);
        }).setHeader("Actions").setAutoWidth(true);
    }

    private void openReviewDialog(Paper paper) {
        Dialog dialog = new Dialog();
        dialog.setWidth("560px");

        H3 heading = new H3(paper.getTitle() != null ? paper.getTitle() : "Review Submission");
        Paragraph meta = new Paragraph(
                "Call Number: " + Objects.toString(paper.getCallNumber(), "N/A")
                        + " | Dept: " + Objects.toString(paper.getDepartment(), "N/A")
                        + " | Year: " + Objects.toString(paper.getYear(), "N/A"));

        TextArea noteField = new TextArea("Reviewer Note (Optional)");
        noteField.setWidthFull();
        noteField.setPlaceholder("Add context for the attached comment PDF...");

        Span commentStatusLabel = new Span("Comment PDFs attached: " + commentService.findByPaperId(paper.getId()).size());

        InMemoryUploadHandler commentUploadHandler = UploadHandler.inMemory((metadata, data) -> {
            Optional<Admin> reviewer = sessionAccountManager.getActiveAdmin();
            if (reviewer == null || reviewer.isEmpty()) {
                showError("Sign in as an Admin to attach comment PDFs.");
                return;
            }
            try {
                Comment savedComment = commentService.addPdfComment(
                        paper,
                        reviewer.get(),
                        noteField.getValue(),
                        metadata.fileName(),
                        metadata.contentType(),
                        metadata.contentLength(),
                        new ByteArrayInputStream(data));

                int count = commentService.findByPaperId(paper.getId()).size();
                commentStatusLabel.setText("Comment PDFs attached: " + count + " (Latest: " + savedComment.getOriginalPdfName() + ")");
                noteField.clear();

                Notification.show("Saved comment PDF for \"" + paper.getTitle() + "\".",
                                3500, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (IOException | IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        Upload commentUpload = new Upload(commentUploadHandler);
        commentUpload.setAcceptedFileTypes("application/pdf", ".pdf");
        commentUpload.setMaxFiles(1);
        commentUpload.setDropAllowed(true);
        commentUpload.addFileRejectedListener(event -> showError(event.getErrorMessage()));

        Button approveBtn = new Button("Approve", event -> {
            dialog.close();
            handleApprove(paper);
        });
        approveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        Button rejectBtn = new Button("Reject", event -> {
            dialog.close();
            handleReject(paper);
        });
        rejectBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        Button closeBtn = new Button("Close", event -> dialog.close());

        HorizontalLayout actions = new HorizontalLayout(approveBtn, rejectBtn, closeBtn);
        actions.setSpacing(true);

        VerticalLayout content = new VerticalLayout(
                heading,
                meta,
                noteField,
                new Paragraph("Upload Comments PDF for this Paper:"),
                commentUpload,
                commentStatusLabel,
                actions);
        content.setPadding(false);
        content.setSpacing(true);
        content.setAlignSelf(FlexComponent.Alignment.END, actions);

        dialog.add(content);
        dialog.open();
    }

    private void handleApprove(Paper paper) {
        Optional<Admin> reviewer = sessionAccountManager.getActiveAdmin();
        if (reviewer == null || reviewer.isEmpty()) {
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
        if (reviewer == null || reviewer.isEmpty()) {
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

    private void refreshGrid() {
        Optional<Admin> activeAdmin = sessionAccountManager.getActiveAdmin();
        Queue<Paper> queue = (activeAdmin != null && activeAdmin.isPresent()
                && activeAdmin.get().getAdminType() == AdminType.PROFESSOR_ADVISER
                && activeAdmin.get().getDepartment() != null)
                ? paperReviewService.pendingQueueForDepartment(activeAdmin.get().getDepartment())
                : paperReviewService.pendingQueue();

        List<Paper> items = new ArrayList<>(queue);
        pendingGrid.setItems(items);
        emptyMessage.setVisible(items.isEmpty());
    }

    private void showError(String message) {
        String text = (message == null || message.isBlank()) ? "Action failed." : message;
        Notification.show(text, 4000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}