package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

// Handling: Navigates to BrowseView with the query as a parameter.
// Contains: Text field and search button.

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.function.Consumer;

/**
 * text box with + Search button.
 * Takes the text and passes it to the right class.
 */
public class SearchBar extends HorizontalLayout {

    private final TextField field = new TextField();

    /** onSearch = the code to run with the keywords when the user searches. */
    public SearchBar(Consumer<String> onSearch) {
        setWidthFull();
        setPadding(false);

        field.setPlaceholder("Search papers by keyword");
        field.setClearButtonVisible(true);
        field.setWidthFull();

        Button search = Theme.button("Search");

        // The same action is used by the button and by the Enter key
        Runnable run = () -> {
            String q = field.getValue().trim();
            if (!q.isEmpty()) {          // ignore empty searches
                onSearch.accept(q);
            }
        };
        search.addClickListener(e -> run.run());
        field.addKeyDownListener(Key.ENTER, e -> run.run());

        add(field, search);
        expand(field);                   // let the text box take the extra width
    }

    /** What is currently typed in the box. */
    public String getValue() {
        return field.getValue();
    }

    /** Fill the box (used when we arrive from the Home page search). */
    public void setValue(String value) {
        field.setValue(value);
    }
}
