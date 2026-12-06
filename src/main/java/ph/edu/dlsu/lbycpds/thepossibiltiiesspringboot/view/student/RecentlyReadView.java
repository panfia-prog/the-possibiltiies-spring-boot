package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls ReadingHistoryService.recent.
// Contains: List of the student's recent papers with last read date.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.ReadingHistory;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Student;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.ReadingHistoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.PaperCard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Optional;

/**
 * Papers the student opened lately (/recently-read).
 * Newest first. A paper is added to this list by PdfViewerView (it calls markRead).
 */
@Route(value = "recently-read", layout = MainLayout.class)
@PageTitle("Recently Read | The Possibilities")
public class RecentlyReadView extends VerticalLayout {

    // How many recent papers to show
    private static final int HOW_MANY = 10;

    public RecentlyReadView(ReadingHistoryService historyService, SessionManager session) {
        VerticalLayout list = new VerticalLayout();
        list.setPadding(false);
        add(Theme.title("Recently Read"), list);

        // History belongs to a student, so we need one signed in
        Optional<Student> student = session.getActiveStudent();
        if (student.isEmpty()) {
            list.add(Theme.emptyMessage("Sign in as a student to see your reading history."));
            return;
        }

        // Newest first. Papers are added here when PdfViewerView calls markRead.
        List<ReadingHistory> history = historyService.recent(student.get(), HOW_MANY);
        if (history.isEmpty()) {
            list.add(Theme.emptyMessage("You have not opened any papers yet."));
        } else {
            history.forEach(entry -> list.add(new PaperCard(entry.getPaper())));
        }
    }
}
