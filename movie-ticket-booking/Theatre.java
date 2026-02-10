import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Theatre {

    private final int theatreId;
    private final String name;
    private final List<ShowTime> showTimes;

    public Theatre(int theatreId) {
        this(theatreId, "Theatre-" + theatreId);
    }

    public Theatre(int theatreId, String name) {
        this.theatreId = theatreId;
        this.name = name == null || name.isBlank() ? "Theatre-" + theatreId : name;
        this.showTimes = new ArrayList<>();
    }

    public int getTheatreId() {
        return theatreId;
    }

    public String getName() {
        return name;
    }

    public boolean addShowTime(ShowTime showTime) {
        if (showTime == null) {
            return false;
        }
        return showTimes.add(showTime);
    }

    public List<ShowTime> getShowTimes() {
        return Collections.unmodifiableList(showTimes);
    }

    public List<ShowTime> getShowTimesForMovie(Movie movie) {
        if (movie == null) {
            return List.of();
        }
        List<ShowTime> results = new ArrayList<>();
        for (ShowTime showTime : showTimes) {
            if (movie.getId().equals(showTime.getMovie().getId())) {
                results.add(showTime);
            }
        }
        return results;
    }
}
