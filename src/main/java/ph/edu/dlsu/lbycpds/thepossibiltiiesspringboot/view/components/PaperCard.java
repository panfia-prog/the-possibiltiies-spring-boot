package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

// Handling: Title, authors, year, call number and categories in a card, with a click action.
// Contains: Title, authors, year, call number and categories in a card, with a click action.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student.PaperDetailView;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLink;

/**
 * Shows the title (a link to the paper's page), call number, year and citation.
 * Used by Home, Browse, My Collections and Recently Read.
 */
public class PaperCard extends Div {

    public PaperCard(Paper paper) {
        // The box itself: green border, white background, some spacing
        getStyle()
                .set("border", "1px solid " + Theme.GREEN)
                .set("background-color", Theme.WHITE)
                .set("padding", "12px")
                .set("margin-bottom", "8px")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        // The title is a link to /paper/{callNumber} (see PaperDetailView)
        RouterLink title = new RouterLink(paper.getTitle(), PaperDetailView.class, paper.getCallNumber());
        title.getStyle().set("color", Theme.DARK_GREEN).set("font-weight", "bold");

        Span info = new Span("Call No.: " + paper.getCallNumber() + "   |   Year: " + paper.getYear());
        info.getStyle().set("display", "block").set("color", "#444444").set("font-size", "0.9em");

        Span citation = new Span(paper.getCitation());
        citation.getStyle().set("display", "block").set("margin-top", "4px");

        add(title, info, citation);
    }
}

