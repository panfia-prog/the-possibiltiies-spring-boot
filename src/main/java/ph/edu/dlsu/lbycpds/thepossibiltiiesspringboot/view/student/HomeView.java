package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls PaperOfTheDayService, RecommendationService, ReadingHistoryService.
// Contains: Paper-of-the-day card, recommended papers, recently read row.

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

    @Route("")
    public class HomeView extends VerticalLayout {
        public HomeView() {
            add(new H2("Home"));    // placeholder, real version in Step 2
        }
    }
