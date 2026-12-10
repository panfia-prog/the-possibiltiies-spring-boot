package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// for paper sorting using merge sorter and paper comprator
// Data structures Used: ArrayList
// Algorithm Used: Merge sort

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm.MergeSorter;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.algorithm.PaperComparators;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

@Service
public class PaperSortService {
    private final MergeSorter mergeSorter;

    public PaperSortService() {
        this.mergeSorter = new MergeSorter();
    }

    public List<Paper> sort(List<Paper> list, String field, boolean asc) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        Comparator<Paper> comparator = PaperComparators.forField(field, asc);
        return mergeSorter.sort(list, comparator);
    }
}
