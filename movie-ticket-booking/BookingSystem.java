import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BookingSystem {
    private final List<Theatre> theatres;
    private final Map<String, Movie> moviesById;
    private final Map<String, List<ShowTime>> showTimesByMovieId;
    private final Map<String, ShowTime> showTimesById;
    private final Map<String, Reservation> reservationsById;

    public BookingSystem() {
        this(new ArrayList<>());
    }

    public BookingSystem(List<Theatre> theatres) {
        this.theatres = new ArrayList<>();
        this.moviesById = new HashMap<>();
        this.showTimesByMovieId = new HashMap<>();
        this.showTimesById = new HashMap<>();
        this.reservationsById = new HashMap<>();

        if (theatres != null) {
            for (Theatre theatre : theatres) {
                addTheatre(theatre);
            }
        }
    }

    public boolean addTheatre(Theatre theatre) {
        if (theatre == null) {
            return false;
        }
        theatres.add(theatre);
        indexTheatre(theatre);
        return true;
    }

    public List<ShowTime> searchMovies(String title) {
        if (title == null || title.isBlank()) {
            return List.of();
        }

        String searchLower = title.toLowerCase();
        LocalDateTime now = LocalDateTime.now();
        List<ShowTime> results = new ArrayList<>();

        for (Movie movie : moviesById.values()) {
            if (movie.getTitle().toLowerCase().contains(searchLower)) {
                List<ShowTime> showTimes = showTimesByMovieId.get(movie.getId());
                if (showTimes != null) {
                    for (ShowTime showTime : showTimes) {
                        if (showTime.getDateTime().isAfter(now)) {
                            results.add(showTime);
                        }
                    }
                }
            }
        }

        return results;
    }

    public List<ShowTime> getShowTimesAtTheatre(Theatre theatre) {
        if (theatre == null) {
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now();
        List<ShowTime> results = new ArrayList<>();
        for (ShowTime showTime : theatre.getShowTimes()) {
            if (showTime.getDateTime().isAfter(now)) {
                results.add(showTime);
            }
        }
        return results;
    }

    public Reservation book(String showTimeId, List<String> seatIds) {
        if (showTimeId == null || showTimeId.isBlank() || seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Invalid booking request");
        }

        ShowTime showTime = showTimesById.get(showTimeId);
        if (showTime == null) {
            throw new IllegalArgumentException("ShowTime not found: " + showTimeId);
        }

        Reservation reservation = new Reservation(
                UUID.randomUUID().toString(),
                showTime,
                seatIds
        );

        showTime.book(reservation);
        reservationsById.put(reservation.getConfirmationId(), reservation);
        return reservation;
    }

    public void cancelReservation(String confirmationId) {
        if (confirmationId == null || confirmationId.isBlank()) {
            throw new IllegalArgumentException("Invalid confirmation id");
        }

        Reservation reservation = reservationsById.get(confirmationId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found: " + confirmationId);
        }

        reservation.getShowTime().cancel(reservation);
        reservationsById.remove(confirmationId);
    }

    public List<Theatre> getTheatres() {
        return Collections.unmodifiableList(theatres);
    }

    private void indexTheatre(Theatre theatre) {
        for (ShowTime showTime : theatre.getShowTimes()) {
            indexShowTime(showTime);
        }
    }

    private void indexShowTime(ShowTime showTime) {
        if (showTime == null) {
            return;
        }
        showTimesById.put(showTime.getId(), showTime);
        Movie movie = showTime.getMovie();
        moviesById.put(movie.getId(), movie);
        showTimesByMovieId
                .computeIfAbsent(movie.getId(), key -> new ArrayList<>())
                .add(showTime);
    }
}
