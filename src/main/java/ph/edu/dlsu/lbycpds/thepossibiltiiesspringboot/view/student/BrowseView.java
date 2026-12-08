package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.student;

// Handling: Calls PaperSearchService for keywords and PaperSortService for ordering. Use pagination or lazy loading if there are many papers.
// Contains: Search bar, sort dropdown, category and year filters, a grid of PaperCard.

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.dto.SearchResult;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Category;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Department;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.CategoryService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperSearchService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper.PaperSortService;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.PaperCard;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.SearchBar;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.components.Theme;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.view.layout.MainLayout;

import java.util.List;

/**
 * BrowseView: the search page (localhost:8080/browse).
 * The user types keywords and sees matching papers, best match first.
 * (Filtering and sorting are Member 2's part and are not here yet.)
 *
 * How a search works (this page only shows the results, it does not rank anything):
 *   1. The user types keywords in the SearchBar, which runs search() below.
 *   2. search() calls PaperSearchService.search(keywords).
 *   3. PaperSearchService asks Bm25Scorer to rank the papers.
 *   4. Bm25Scorer uses InvertedIndex: tokenize() cleans the keywords (lowercase,
 *      removes stop words like "the" and "of"), then postings(word) gives the
 *      papers that contain each word. BM25 turns that into a score, and a
 *      PriorityQueue keeps only the top 50.
 *   5. PaperSearchService returns the papers best match first, and we show a
 *      PaperCard for each one.
 *
 * Good to know:
 *   - The index is built once when the app starts (PaperSearchService.rebuildIndex),
 *     so if there are no public papers at startup, every search says "No papers found."
 *   - A paper approved later only becomes searchable if the approval code calls
 *     searchService.refreshPaper(paper).
 *   - Searching only stop words (for example "the of") finds nothing,
 *     because those words are removed before matching.
 */
@Route(value = "browse", layout = MainLayout.class)
@PageTitle("Browse | The Possibilities")
public class BrowseView extends VerticalLayout implements BeforeEnterObserver {
    private enum SortOption {
        RELEVANCE("Relevance (Best Match)"),
        NEWEST_YEAR("Year: Newest First"),
        OLDEST_YEAR("Year: Oldest First"),
        TITLE_ASC("Title: A - Z"),
        TITLE_DESC("Title: Z - A"),
        AUTHOR_ASC("Author: A - Z");

        private final String label;

        SortOption(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
    private final PaperSearchService searchService;                 // does the real searching
    private final SearchBar searchBar = new SearchBar(this::search); // runs search() when used
    private final Span resultCount = new Span();                    // "3 paper(s) found"
    private final VerticalLayout results = new VerticalLayout();    // the list of PaperCards

    public BrowseView(PaperSearchService searchService) {
        this.searchService = searchService;
        results.setPadding(false);
        add(Theme.title("Browse Papers"), searchBar, resultCount, results);
        showPrompt();
    }

    /**
     * Runs every time the page opens.
     * If we came from the Home search, the address has ?q=keywords, so we search right away.
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getLocation().getQueryParameters().getParameters().getOrDefault("q", List.of())
                .stream().findFirst().ifPresent(q -> {
                    searchBar.setValue(q);
                    search(q);
                });
    }

    // Ask the search service, then show only the papers (we drop the scores)
    private void search(String keywords) {
        // PaperSearchService uses InvertedIndex + Bm25Scorer and returns the
        // results already ordered by BM25 score (best match first), so we keep that order
        List<Paper> papers = searchService.search(keywords).stream()
                .map(SearchResult::getPaper)
                .toList();
        showResults(papers);
    }

    // Message shown before the user has searched
    private void showPrompt() {
        resultCount.setText("");
        results.removeAll();
        results.add(Theme.emptyMessage("Enter keywords above to search papers."));
    }

    // Shows the count and one PaperCard per paper (or "No papers found.")
    private void showResults(List<Paper> papers) {
        results.removeAll();
        resultCount.setText(papers.size() + " paper(s) found");
        if (papers.isEmpty()) {
            results.add(Theme.emptyMessage("No papers found."));
        } else {
            papers.forEach(p -> results.add(new PaperCard(p)));
        }
    }
}

