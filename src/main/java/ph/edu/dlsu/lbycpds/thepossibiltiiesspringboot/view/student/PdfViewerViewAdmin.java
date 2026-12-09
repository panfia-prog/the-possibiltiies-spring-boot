package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Admin;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.FileStorageService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.AdminLayout;

// Handling: Allows admins to view PDFs for any paper regardless of public catalog visibility or status.
// Contains: PDF embedded through a DownloadHandler in an IFrame.

@Route(value = "pdfAdmin", layout = AdminLayout.class)
public class PdfViewerViewAdmin extends VerticalLayout implements HasUrlParameter<String> {

    private final PaperService paperService;
    private final FileStorageService fileStorageService;
    private final SessionManager sessionAccountManager;
    private final PaperRepository paperRepository;

    private final H2 titleHeading = new H2("PDF Viewer");
    private final Paragraph statusMessage = new Paragraph();
    private final IFrame pdfFrame = new IFrame();
    private final Button backButton = new Button("Back");

    public PdfViewerViewAdmin(
            PaperService paperService,
            FileStorageService fileStorageService,
            SessionManager sessionManager, PaperRepository paperRepository) {
        this.paperService = paperService;
        this.fileStorageService = fileStorageService;
        this.sessionAccountManager = sessionManager;
        this.paperRepository = paperRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        Optional<Admin> admin = sessionAccountManager.getActiveAdmin();
        boolean isAdmin = admin != null && admin.isPresent();

        if (!isAdmin) {
            backButton.addClickListener(event ->
                    getUI().ifPresent(ui -> ui.navigate("browse")));
        } else {
            backButton.addClickListener(event ->
                    getUI().ifPresent(ui -> ui.navigate("admin/dashboard")));
        }

        HorizontalLayout header = new HorizontalLayout(backButton, titleHeading);
        header.setAlignItems(Alignment.CENTER);

        pdfFrame.setWidth("100%");
        pdfFrame.setHeight("75vh");
        pdfFrame.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        pdfFrame.setVisible(false);

        statusMessage.setVisible(false);

        add(header, statusMessage, pdfFrame);
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {
        pdfFrame.setVisible(false);
        statusMessage.setVisible(false);

        if (parameter == null || parameter.isBlank()) {
            titleHeading.setText("PDF Viewer");
            showFallback("No paper selected.");
            return;
        }

        Optional<Paper> found = resolvePaper(parameter.trim());
        if (found.isEmpty()) {
            titleHeading.setText("PDF Viewer");
            showFallback("Paper not found.");
            return;
        }

        Paper paper = found.get();
        titleHeading.setText(paper.getTitle() != null ? paper.getTitle() : "PDF Viewer");

        String pdfPath = paper.getPdfPath();
        if (pdfPath == null || pdfPath.isBlank()) {
            showFallback("No PDF file is attached to this paper.");
            return;
        }

        try (InputStream probe = fileStorageService.load(pdfPath)) {
            // Verify the stored PDF exists and can be opened before wiring the frame
        } catch (IOException ex) {
            showFallback("Attached PDF file could not be loaded.");
            return;
        }

        String downloadName = buildPdfFileName(paper);
        DownloadHandler handler = DownloadHandler.fromInputStream(downloadEvent -> {
            try {
                InputStream stream = fileStorageService.load(pdfPath);
                return new DownloadResponse(stream, downloadName, "application/pdf", -1L);
            } catch (IOException ex) {
                return DownloadResponse.error(404, ex);
            }
        }).inline();

        pdfFrame.setSrc(handler);
        pdfFrame.setVisible(true);
    }

    private Optional<Paper> resolvePaper(String param) {
        Optional<Paper> byCallNumber = paperRepository.findByCallNumber(param);
        if (byCallNumber.isPresent()) {
            return byCallNumber;
        }
        try {
            int id = Integer.parseInt(param);
            return paperService.findById(id);
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }
    private String buildPdfFileName(Paper paper) {
        String base = (paper.getCallNumber() != null && !paper.getCallNumber().isBlank())
                ? paper.getCallNumber()
                : "paper-" + paper.getId();
        return base.replaceAll("[^a-zA-Z0-9._-]", "_") + ".pdf";
    }

    private void showFallback(String message) {
        statusMessage.setText(message);
        statusMessage.setVisible(true);
        pdfFrame.setVisible(false);
    }
}