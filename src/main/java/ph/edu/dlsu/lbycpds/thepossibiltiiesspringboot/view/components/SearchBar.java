package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

// Handling: Navigates to BrowseView with the query as a parameter.
// Contains: Text field and search button.

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.QueryParameters;
import java.util.Map;

public class SearchBar extends HorizontalLayout {

    private final TextField field = new TextField();
    private final Button button = new Button("Search");

    public SearchBar() {
        field.setPlaceholder("Search papers...");
        field.setClearButtonVisible(true);
        add(field, button);
        // TODO 1: clicking the button calls search()
        // TODO 2: pressing Enter in the field also calls search()
    }

    private void search() {
        // TODO 3: read the text, trim it
        // TODO 4: navigate to BrowseView with the text as a query parameter
    }
}