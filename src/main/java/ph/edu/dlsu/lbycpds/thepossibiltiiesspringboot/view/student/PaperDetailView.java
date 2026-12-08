package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: If the status is ARCHIVED, hide the PDF button but still show the details.
// Contains:Title, authors, year, citation, call number, abstract, categories, "Read PDF" and "Add to collection" buttons.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.database.PaperRepository;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.*;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CollectionService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.ReadingHistoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * PaperDetailView: the page for one paper, at /paper/{callNumber}.
 * Shows the paper's details, an Open PDF button, and a dropdown
 * to add the paper to one of the student's collections.
 */
@Route(value = "paper", layout = MainLayout.class)
@PageTitle("Paper | The Possibilities")
// HasUrlParameter<String> lets this page receive the call number from the link
public class PaperDetailView extends VerticalLayout implements HasUrlParameter<String> {

    private final PaperRepository paperRepository;
    private final PaperService paperService;
    private final CollectionService collectionService;
    private final SessionManager session;
    private final ReadingHistoryService readingHistoryService;

    private final Div details = new Div();                          // box with the paper's info
    private final ComboBox<PaperCollection> collections = new ComboBox<>("Add to collection");
    private final Button addToCollection = Theme.button("Add");
    private final Button openPdf = Theme.button("Open PDF");
    private Paper paper;                                            // the paper being shown

    public PaperDetailView(PaperRepository paperRepository, PaperService paperService,
                           CollectionService collectionService, SessionManager session, ReadingHistoryService readingHistoryService) {
        this.paperRepository = paperRepository;
        this.paperService = paperService;
        this.collectionService = collectionService;
        this.session = session;
        this.readingHistoryService = readingHistoryService;

        details.setWidthFull();
        details.getStyle()
                .set("border", "1px solid " + Theme.GREEN)
                .set("padding", "16px")
                .set("box-sizing", "border-box");

        // Back = same as the browser's back button
        Button back = new Button("Back", e -> UI.getCurrent().getPage().getHistory().back());

        // The dropdown shows each collection's name
        collections.setItemLabelGenerator(PaperCollection::getName);

        addToCollection.addClickListener(e -> addToChosenCollection());

        // PdfViewerView is the one that records the paper in Recently Read (markRead),
        openPdf.addClickListener(event -> {
            Optional<Student> student = session.getActiveStudent();
            if (paper != null && paper.getCallNumber() != null && !paper.getCallNumber().isBlank()) {
                getUI().ifPresent(ui -> ui.navigate(PdfViewerView.class, paper.getCallNumber()));
            } else if (paper != null) {
                getUI().ifPresent(ui -> ui.navigate(PdfViewerView.class, String.valueOf(paper.getId())));
            }
            readingHistoryService.markRead(student.get(),paper);
        });

        HorizontalLayout actions = new HorizontalLayout(openPdf, collections, addToCollection);
        actions.setDefaultVerticalComponentAlignment(Alignment.END);

        add(back, details, actions);
    }

    /** Vaadin calls this with the call number from the address when the page opens. */
    @Override
    public void setParameter(BeforeEvent event, String callNumber) {
        // Find the paper by call number, but only if it is public in the catalog.
        // Hidden or pending papers give "Paper not found."
        paper = paperRepository.findByCallNumber(callNumber)
                .flatMap(p -> paperService.findPublicById(p.getId()))
                .orElse(null);
        showPaper();
        loadCollections();
    }

    // Fills the details box with the paper's information
    private void showPaper() {
        details.removeAll();
        boolean found = paper != null;
        openPdf.setVisible(found);
        if (!found) {
            details.add(Theme.emptyMessage("Paper not found."));
            return;
        }

        // An archived paper keeps its details but hides the PDF
        boolean pdfAvailable = paper.getStatus() == PaperStatus.APPROVED && paper.getPdfPath() != null;
        openPdf.setEnabled(pdfAvailable);

        details.add(Theme.title(paper.getTitle()));
        addLine("Call No.: " + paper.getCallNumber());
        addLine("Year: " + paper.getYear());
        addLine("Authors: " + paper.getAuthors());
        addLine("Department: " + paper.getDepartment());
        addLine("Categories: " + paper.getCategories().stream()
                .map(Category::getName).sorted().collect(Collectors.joining(", ")));
        addLine("Citation: " + paper.getCitation());
        addLine("Abstract: " + paper.getAbstractText());
        if (!pdfAvailable) {
            addLine("The PDF is not available for this paper.");
        }
    }

    // Adds one line of text to the details box
    private void addLine(String text) {
        Span s = new Span(text);
        s.getStyle().set("display", "block").set("margin-top", "6px");
        details.add(s);
    }

    // Fills the collection dropdown. Only students see it (admins have no collections).
    private void loadCollections() {
        Optional<Student> student = session.getActiveStudent();
        boolean show = paper != null && student.isPresent();
        collections.setVisible(show);
        addToCollection.setVisible(show);
        if (show) {
            collections.clear();
            collections.setItems(collectionService.listFor(student.get()));
        }
    }

    // Runs when the student clicks Add: puts this paper into the chosen collection
    private void addToChosenCollection() {
        PaperCollection chosen = collections.getValue();
        if (chosen == null) {
            Notification.show("Choose a collection first.");
            return;
        }
        Optional<Student> student = session.getActiveStudent();
        if (student.isEmpty()) {
            Notification.show("Sign in as a student first.");
            return;
        }
        try {
            collectionService.addPaper(student.get(), chosen.getId(), paper.getId());
            Notification.show("Added to " + chosen.getName());
        } catch (RuntimeException ex) {
            // The service throws an error with a readable message (e.g. not your collection)
            Notification.show(ex.getMessage());
        }
    }
}
