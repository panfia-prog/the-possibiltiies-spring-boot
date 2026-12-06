package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls CollectionService. A delete button removes a paper from the collection only, not from the repository.
// Contains: List of collections, create and rename dialogs, papers inside each one.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.PaperCollection;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CollectionService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.PaperCard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * MyCollectionsView: the student's personal collections (/my-collections).
 * They can create a collection, rename it, and remove papers from it.
 * Each collection is a dropdown section that opens to show its papers.
 */
@Route(value = "my-collections", layout = MainLayout.class)
@PageTitle("My Collections | The Possibilities")
public class MyCollectionsView extends VerticalLayout {

    private final CollectionService collectionService;
    private final SessionManager session;

    private final TextField newName = new TextField();               // box for a new collection's name
    private final VerticalLayout list = new VerticalLayout();        // where the collections are shown

    public MyCollectionsView(CollectionService collectionService, SessionManager session) {
        this.collectionService = collectionService;
        this.session = session;
        list.setPadding(false);

        newName.setPlaceholder("New collection name");
        Button create = Theme.button("Create");
        create.addClickListener(e -> {
            // Collections belong to a student, so we need one signed in
            Optional<Student> student = session.getActiveStudent();
            if (student.isEmpty()) {
                Notification.show("Sign in as a student first.");
                return;
            }
            try {
                collectionService.create(student.get(), newName.getValue());
                newName.clear();
                refresh();                       // redraw the list with the new collection
            } catch (RuntimeException ex) {
                // e.g. empty name or a name you already used
                Notification.show(ex.getMessage());
            }
        });

        add(Theme.title("My Collections"), new HorizontalLayout(newName, create), list);
        refresh();
    }

    // Reloads the student's collections from the service and redraws the list
    private void refresh() {
        list.removeAll();
        Optional<Student> student = session.getActiveStudent();
        if (student.isEmpty()) {
            list.add(Theme.emptyMessage("Sign in as a student to see your collections."));
            return;
        }
        List<PaperCollection> collections = collectionService.listFor(student.get());
        if (collections.isEmpty()) {
            list.add(Theme.emptyMessage("You have no collections yet."));
            return;
        }
        for (PaperCollection collection : collections) {
            list.add(buildCollection(student.get(), collection));
        }
    }

    // Builds one collection: a rename row, then its papers each with a Remove button
    private Details buildCollection(Student student, PaperCollection collection) {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        // Rename row: the box starts with the current name
        TextField rename = new TextField();
        rename.setValue(collection.getName());
        Button renameButton = new Button("Rename", e -> {
            try {
                collectionService.rename(student, collection.getId(), rename.getValue());
                refresh();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });
        content.add(new HorizontalLayout(rename, renameButton));

        if (collection.getPapers().isEmpty()) {
            content.add(Theme.emptyMessage("This collection is empty."));
        }

        // The papers are sorted by title so they do not jump around
        collection.getPapers().stream()
                .sorted(Comparator.comparing(Paper::getTitle))
                .forEach(paper -> {
                    PaperCard card = new PaperCard(paper);
                    Button remove = new Button("Remove", e -> {
                        try {
                            collectionService.removePaper(student, collection.getId(), paper.getId());
                            refresh();
                        } catch (RuntimeException ex) {
                            Notification.show(ex.getMessage());
                        }
                    });
                    // Card on the left (takes the free space), Remove button on the right
                    HorizontalLayout row = new HorizontalLayout(card, remove);
                    row.setWidthFull();
                    row.expand(card);
                    row.setDefaultVerticalComponentAlignment(Alignment.CENTER);
                    content.add(row);
                });

        // The dropdown header shows the name and how many papers are inside
        Details details = new Details(collection.getName() + " (" + collection.getPapers().size() + ")", content);
        details.getStyle().set("border", "1px solid " + Theme.GREEN).set("padding", "8px").set("width", "100%");
        return details;
    }
}
