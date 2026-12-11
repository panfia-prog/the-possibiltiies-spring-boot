package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.PaperSubmissionForm;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Comment;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperStatus;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CategoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CommentService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.FileStorageService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperReviewService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util.CallNumberGenerator;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;

@Route(value = "submit", layout = MainLayout.class)
public class SubmitPaperView extends VerticalLayout implements BeforeEnterObserver {

    private final PaperReviewService paperReviewService;
    private final PaperService paperService;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;
    private final CommentService commentService;
    private final SessionManager sessionAccountManager;

    private final TextField titleField = new TextField("Title");
    private final IntegerField yearField = new IntegerField("Publication Year");
    private final TextField authorsField = new TextField("Authors");
    private final TextField citationField = new TextField("Citation");
    private final ComboBox<Department> departmentField = new ComboBox<>("Department / Strand");
    private final MultiSelectComboBox<Category> categoriesField = new MultiSelectComboBox<>("Categories");
    private final TextArea abstractField = new TextArea("Abstract");

    private final Upload pdfUpload = new Upload();

    private byte[] uploadedPdfBytes;
    private String uploadedFileName;
    private String uploadedMimeType;
    private long uploadedFileSize;
    private final Paragraph statusBanner = new Paragraph();
    private final Grid<Paper> submissionsGrid = new Grid<>(Paper.class, false);

    public SubmitPaperView(
            PaperReviewService paperReviewService,
            PaperService paperService,
            CategoryService categoryService,
            FileStorageService fileStorageService,
            CommentService commentService,
            SessionManager sessionAccountManager) {
        this.paperReviewService = paperReviewService;
        this.paperService = paperService;
        this.categoryService = categoryService;
        this.fileStorageService = fileStorageService;
        this.commentService = commentService;
        this.sessionAccountManager = sessionAccountManager;

        setSpacing(true);
        setPadding(true);

        add(new H2("Submit Research Paper"));
        statusBanner.setVisible(false);
        add(statusBanner);

        configureFields();
        configureUpload();
        configureSubmissionsGrid();

        Button submitButton = new Button("Submit for Review", event -> handleSubmit());
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        FormLayout formLayout = new FormLayout(
                titleField,
                yearField,
                authorsField,
                departmentField,
                citationField,
                categoriesField,
                abstractField
        );
        formLayout.setColspan(titleField, 2);
        formLayout.setColspan(abstractField, 2);

        add(formLayout, new H3("Upload PDF"), pdfUpload, submitButton, new H3("My Submissions"), submissionsGrid);
        refreshSubmissions();
    }

    private void configureFields() {
        int currentYear = LocalDate.now().getYear();
        titleField.setRequiredIndicatorVisible(true);

        yearField.setValue(currentYear);
        yearField.setMin(PaperSubmissionForm.MIN_YEAR);
        yearField.setMax(currentYear);
        yearField.setRequiredIndicatorVisible(true);

        authorsField.setRequiredIndicatorVisible(true);
        authorsField.setPlaceholder("e.g., Tomas, Salo, Gonzalez");

        citationField.setPlaceholder("APA or standard citation");

        departmentField.setItems(Department.STEM, Department.ABM, Department.GAS, Department.HUMSS, Department.ICT);
        departmentField.setRequiredIndicatorVisible(true);

        categoriesField.setItems(categoryService.list());
        categoriesField.setItemLabelGenerator(Category::getName);

        abstractField.setMinHeight("120px");
    }

    private void configureUpload() {
        pdfUpload.setAcceptedFileTypes("application/pdf", ".pdf");
        pdfUpload.setMaxFiles(1);

        pdfUpload.setUploadHandler(UploadHandler.inMemory((metadata, data) -> {
            uploadedFileName = metadata.fileName();
            uploadedMimeType = metadata.contentType();
            uploadedFileSize = data.length;
            uploadedPdfBytes = data;
        }));

        pdfUpload.addFileRejectedListener(event -> showError(event.getErrorMessage()));
    }

    private void configureSubmissionsGrid() {
        submissionsGrid.addColumn(Paper::getTitle).setHeader("Title").setAutoWidth(true);
        submissionsGrid.addColumn(Paper::getYear).setHeader("Year").setWidth("100px");
        submissionsGrid.addColumn(Paper::getDepartment).setHeader("Department").setAutoWidth(true);
        submissionsGrid.addColumn(Paper::getStatus).setHeader("Status").setAutoWidth(true);
        submissionsGrid.addColumn(Paper::getCallNumber).setHeader("Call Number").setAutoWidth(true);

        submissionsGrid.addComponentColumn(this::buildCommentsCell)
                .setHeader("Comments")
                .setFlexGrow(1)
                .setAutoWidth(true);
    }

    private HorizontalLayout buildCommentsCell(Paper paper) {
        HorizontalLayout cell = new HorizontalLayout();
        cell.setSpacing(true);
        cell.setAlignItems(FlexComponent.Alignment.CENTER);

        PaperStatus status = paper.getStatus();
        if (status != PaperStatus.APPROVED && status != PaperStatus.REJECTED) {
            cell.add(new Span("—"));
            return cell;
        }

        List<Comment> comments = commentService.findByPaperId(paper.getId());
        cell.add(new Span(formatDecisionComments(comments)));

        findLatestCommentWithPdf(comments).ifPresent(commentWithPdf -> {
            String fileName = buildCommentFileName(paper, commentWithPdf);
            DownloadHandler handler = DownloadHandler.fromInputStream(downloadEvent -> {
                try {
                    InputStream stream = fileStorageService.load(commentWithPdf.getPdfPath());
                    return new DownloadResponse(stream, fileName, "application/pdf", -1L);
                } catch (IOException ex) {
                    return DownloadResponse.error(404, ex);
                }
            });

            Anchor downloadLink = new Anchor(handler, "");
            downloadLink.getElement().setAttribute("download", true);

            Button downloadBtn = new Button("Download PDF");
            downloadBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            downloadLink.add(downloadBtn);

            cell.add(downloadLink);
        });

        return cell;
    }

    private Optional<Comment> findLatestCommentWithPdf(List<Comment> comments) {
        if (comments == null) {
            return Optional.empty();
        }
        return comments.stream()
                .filter(c -> c.getPdfPath() != null && !c.getPdfPath().isBlank())
                .findFirst();
    }

    private String buildCommentFileName(Paper paper, Comment comment) {
        String raw = (comment.getOriginalPdfName() != null && !comment.getOriginalPdfName().isBlank())
                ? comment.getOriginalPdfName().trim()
                : ((paper.getCallNumber() != null && !paper.getCallNumber().isBlank())
                   ? paper.getCallNumber().trim() + "-comment.pdf"
                   : "paper-" + paper.getId() + "-comment.pdf");
        String sanitized = raw.replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitized.toLowerCase(Locale.ROOT).endsWith(".pdf") ? sanitized : sanitized + ".pdf";
    }

    private String formatDecisionComments(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return "No comments";
        }

        Comment latest = comments.get(0);
        String textPart = (latest.getCommentText() != null && !latest.getCommentText().isBlank())
                ? latest.getCommentText().trim()
                : "";
        String pdfPart = (latest.getOriginalPdfName() != null && !latest.getOriginalPdfName().isBlank())
                ? "PDF: " + latest.getOriginalPdfName().trim()
                : (latest.getPdfPath() != null && !latest.getPdfPath().isBlank() ? "PDF attached" : "");

        String summary;
        if (!textPart.isEmpty() && !pdfPart.isEmpty()) {
            summary = textPart + " (" + pdfPart + ")";
        } else if (!textPart.isEmpty()) {
            summary = textPart;
        } else if (!pdfPart.isEmpty()) {
            summary = pdfPart;
        } else {
            summary = "Comment attached";
        }

        return comments.size() > 1
                ? summary + " (+" + (comments.size() - 1) + " more)"
                : summary;
    }

    private void handleSubmit() {
        Optional<Student> student = sessionAccountManager.getActiveStudent();
        if (student == null || student.isEmpty()) {
            showError("Please sign in as a student to submit a paper.");
            return;
        }

        if (uploadedPdfBytes == null || uploadedPdfBytes.length == 0
                || uploadedFileName == null || uploadedFileName.isBlank()) {
            showError("Please upload a PDF file.");
            return;
        }

        PaperSubmissionForm form = new PaperSubmissionForm();
        form.setTitle(titleField.getValue());
        form.setYear(yearField.getValue() != null ? yearField.getValue() : 0);
        form.setAuthors(authorsField.getValue());
        form.setCitation(citationField.getValue());
        form.setDepartment(departmentField.getValue());
        form.setAbstractText(abstractField.getValue());
        Set<Integer> selectedCategoryIds = categoriesField.getSelectedItems().stream()
                .map(Category::getId)
                .collect(Collectors.toSet());
        form.setCategoryIds(selectedCategoryIds);
        form.setFileName(uploadedFileName);
        form.setMimeType(uploadedMimeType);
        form.setFileSize(uploadedFileSize);
        form.setPdfInputStream(new ByteArrayInputStream(uploadedPdfBytes));

        try {
            form.validate();

            int nextSequence = paperService.findAll().size() + 1;
            String candidateCallNumber;
            do {
                candidateCallNumber = CallNumberGenerator.generate(form.getDepartment(), form.getYear(), nextSequence++);
            } while (paperService.existsByCallNumber(candidateCallNumber));

            String savedPdfPath = fileStorageService.save(
                    candidateCallNumber,
                    form.getFileName(),
                    form.getMimeType(),
                    form.getFileSize(),
                    form.getPdfInputStream()
            );

            Paper paper = new Paper();
            paper.setTitle(form.getTitle().trim());
            paper.setYear(form.getYear());
            paper.setAuthors(form.getAuthors().trim());
            paper.setCitation(form.getCitation() != null ? form.getCitation().trim() : "");
            paper.setAbstractText(form.getAbstractText() != null ? form.getAbstractText().trim() : "");
            paper.setDepartment(form.getDepartment());
            paper.setStatus(PaperStatus.PENDING);
            paper.setCatalogVisible(false);
            paper.setSubmittedAt(LocalDateTime.now());
            paper.setCategories(new HashSet<>(categoriesField.getSelectedItems()));
            paper.setCallNumber(candidateCallNumber);
            paper.setPdfPath(savedPdfPath);

            paperReviewService.submit(paper, student.get().getEmail());

            statusBanner.setText("Submitted \"" + paper.getTitle() + "\" — Pending review.");
            statusBanner.setVisible(true);

            Notification.show("Paper submitted and is now Pending review.", 4000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            clearForm();
            refreshSubmissions();
        } catch (IllegalArgumentException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshSubmissions() {
        Optional<Student> student = sessionAccountManager.getActiveStudent();
        if (student == null || student.isEmpty()) {
            submissionsGrid.setItems(Collections.emptyList());
            return;
        }
        List<Paper> mine = paperService.findBySubmittedBy(student.get().getEmail());
        submissionsGrid.setItems(mine);
    }

    private void clearForm() {
        titleField.clear();
        yearField.setValue(LocalDate.now().getYear());
        authorsField.clear();
        citationField.clear();
        departmentField.clear();
        categoriesField.clear();
        abstractField.clear();
        pdfUpload.clearFileList();
        uploadedPdfBytes = null;
        uploadedFileName = null;
        uploadedMimeType = null;
        uploadedFileSize = 0;
    }

    private void showError(String message) {
        String text = (message == null || message.isBlank()) ? "Unable to submit paper." : message;
        Notification.show(text, 4000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        refreshSubmissions();
    }
}
