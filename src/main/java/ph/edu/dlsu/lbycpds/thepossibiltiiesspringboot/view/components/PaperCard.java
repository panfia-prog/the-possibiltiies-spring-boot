package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

// Handling: Title, authors, year, call number and categories in a card, with a click action.
// Contains: Title, authors, year, call number and categories in a card, with a click action.

import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

public class PaperCard extends Div {

    public PaperCard(Paper paper) {
        // TODO 1: style the card: border, padding, rounded corners, pointer cursor
        // TODO 2: title (bold)
        // TODO 3: one line with authors, year and call number
        // TODO 4: category chips (one small Span per category)
        // TODO 5: if the paper is ARCHIVED, add an "Archived" badge
        // TODO 6: clicking the card navigates to "paper/" + paper.getId()
    }
}
