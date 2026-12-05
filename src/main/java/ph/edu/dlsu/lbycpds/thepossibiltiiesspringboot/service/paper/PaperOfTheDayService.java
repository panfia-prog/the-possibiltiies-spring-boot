package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

// Pick a random approved paper once per day and cache it by date.
// Contains: getToday:

import org.springframework.stereotype.Service;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;
import java.time.LocalDate;
import java.util.*;

@Service
public class PaperOfTheDayService {

    private final PaperService paperService;
    private LocalDate pickedOn;
    private int pickedId;

    public PaperOfTheDayService(PaperService paperService) {
        this.paperService = paperService;
    }

    public synchronized Optional<Paper> getToday() {
        List<Paper> approved = new ArrayList<>(paperService.findApproved());
        if (approved.isEmpty()) return Optional.empty();
        approved.sort(Comparator.comparingInt(Paper::getId));   // stable order

        LocalDate today = LocalDate.now();
        if (today.equals(pickedOn)) {                           // already picked today
            for (Paper paper : approved) {
                if (paper.getId() == pickedId) return Optional.of(paper);
            }
        }

        int position = Math.floorMod(today.toEpochDay(), approved.size());
        Paper pick = approved.get(position);
        pickedOn = today;
        pickedId = pick.getId();
        return Optional.of(pick);
    }
}