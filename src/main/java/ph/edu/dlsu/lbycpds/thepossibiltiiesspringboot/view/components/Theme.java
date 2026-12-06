package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;

/**
 * For green and white colors and small UI helpers.
 * Every view calls these. No need to declare them in each view file.
 * To change the shade of green, edit the hex codes below.
 */
public final class Theme {

    // The colors used all over the site
    public static final String GREEN = "#2e7d32";
    public static final String DARK_GREEN = "#1b5e20";
    public static final String LIGHT_GREEN = "#e8f5e9";
    public static final String WHITE = "#ffffff";

    // Private constructor: this class only holds helpers, nobody should create a Theme object
    private Theme() {}

    /** Big page title (dark green), e.g. "Browse Papers". */
    public static H2 title(String text) {
        H2 h = new H2(text);
        h.getStyle().set("color", DARK_GREEN).set("margin", "0");
        return h;
    }

    /** Smaller heading with a green line under it, e.g. "Paper of the Day". */
    public static H3 sectionTitle(String text) {
        H3 h = new H3(text);
        h.getStyle().set("color", GREEN)
                .set("margin", "16px 0 0 0")
                .set("border-bottom", "2px solid " + GREEN)
                .set("width", "100%");
        return h;
    }

    /** Main button (filled green). The green comes from the settings in MainLayout. */
    public static Button button(String text) {
        Button b = new Button(text);
        b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return b;
    }

    /** Grey message shown when a list is empty, e.g. "No papers found." */
    public static Span emptyMessage(String text) {
        Span s = new Span(text);
        s.getStyle().set("color", "#555555");
        return s;
    }
}


