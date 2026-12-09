package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls PaperOfTheDayService, RecommendationService, ReadingHistoryService.
// Contains: Paper-of-the-day card, recommended papers, recently read row.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.account.SessionManager;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperOfTheDayService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.RecommendationService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.PaperCard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.SearchBar;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

/**
 * HomeView: the first page (localhost:8080/).
 * Shows a search bar, the Paper of the Day, and recommended papers.
 */
@Route(value = "home", layout = MainLayout.class)   // "home" = the main address
@PageTitle("Home | The Possibilities")
public class HomeView extends VerticalLayout {

    // Empty areas that we fill with papers below
    private final Div paperOfTheDay = new Div();
    private final VerticalLayout recommended = new VerticalLayout();

    // Spring gives us the services we ask for in the constructor
    public HomeView(PaperOfTheDayService paperOfTheDayService,
                    RecommendationService recommendationService,
                    SessionManager session) {
        recommended.setPadding(false);
        paperOfTheDay.setWidthFull();

        // Searching here opens the Browse page and passes the keywords as ?q=...
        SearchBar searchBar = new SearchBar(query ->
                UI.getCurrent().navigate("browse", QueryParameters.simple(Map.of("q", query))));

        add(Theme.title("The Possibilities"),
                searchBar,
                Theme.sectionTitle("Paper of the Day"),
                paperOfTheDay,
                Theme.sectionTitle("Recommended for You"),
                recommended);

        // Paper of the Day: one approved paper, picked once per day
        setPaperOfTheDay(paperOfTheDayService.getToday().orElse(null));

        // Recommendations are per student. Other accounts (like admins) get the empty message.
        session.getActiveStudent().ifPresentOrElse(
                student -> setRecommended(recommendationService.recommendFor(student)),
                () -> setRecommended(List.of()));
    }

    // Shows the paper of the day, or a message if there is none
    private void setPaperOfTheDay(Paper paper) {
        paperOfTheDay.removeAll();
        if (paper == null) {
            paperOfTheDay.add(Theme.emptyMessage("No paper of the day yet."));
        } else {
            paperOfTheDay.add(new PaperCard(paper));
        }
    }

    // Shows the recommended papers, or a message if there are none
    private void setRecommended(List<Paper> papers) {
        recommended.removeAll();
        if (papers.isEmpty()) {
            recommended.add(Theme.emptyMessage("No recommendations yet. Read or save some papers first."));
        } else {
            papers.forEach(p -> recommended.add(new PaperCard(p)));
        }
    }
}
