public class ShowTime {
    public static final char FIRST_ROW = 'A';
    public static final char LAST_ROW = 'Z';
    public static final int FIRST_SEAT = 0;
    public static final int LAST_SEAT = 20;

    private final String id;
    private final Theatre theatre;
    private final java.time.LocalDateTime dateTime;
    private final String screenLabel;
    private final Movie movie;
    private final java.util.List<Reservation> reservations;

    public ShowTime(
            String id,
            Theatre theatre,
            Movie movie,
            java.time.LocalDateTime dateTime,
            String screenLabel
    ) {
        this.id = id;
        this.theatre = theatre;
        this.movie = movie;
        this.dateTime = dateTime;
        this.screenLabel = screenLabel;
        this.reservations = new java.util.ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Theatre getTheatre() {
        return theatre;
    }

    public java.time.LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getScreenLabel() {
        return screenLabel;
    }

    public Movie getMovie() {
        return movie;
    }

    public synchronized boolean isAvailable(String seatId) {
        for (Reservation reservation : reservations) {
            if (reservation.getSeatIds().contains(seatId)) {
                return false;
            }
        }
        return true;
    }

    public synchronized java.util.List<String> getAvailableSeats() {
        java.util.Set<String> booked = new java.util.HashSet<>();
        for (Reservation reservation : reservations) {
            booked.addAll(reservation.getSeatIds());
        }

        java.util.List<String> available = new java.util.ArrayList<>();
        for (char row = FIRST_ROW; row <= LAST_ROW; row++) {
            for (int seat = FIRST_SEAT; seat <= LAST_SEAT; seat++) {
                String seatId = row + Integer.toString(seat);
                if (!booked.contains(seatId)) {
                    available.add(seatId);
                }
            }
        }
        return available;
    }

    public synchronized void book(Reservation reservation) {
        if (reservation == null || reservation.getSeatIds().isEmpty()) {
            throw new IllegalArgumentException("Must select at least one seat");
        }

        for (String seatId : reservation.getSeatIds()) {
            if (!isValidSeatId(seatId)) {
                throw new IllegalArgumentException("Invalid seat id: " + seatId);
            }
        }

        for (String seatId : reservation.getSeatIds()) {
            if (!isAvailable(seatId)) {
                throw new IllegalStateException("Seat unavailable: " + seatId);
            }
        }

        reservations.add(reservation);
    }

    public synchronized void cancel(Reservation reservation) {
        if (reservation == null) {
            return;
        }
        reservations.remove(reservation);
    }

    private boolean isValidSeatId(String seatId) {
        if (seatId == null || seatId.length() < 2) {
            return false;
        }
        char row = seatId.charAt(0);
        if (row < FIRST_ROW || row > LAST_ROW) {
            return false;
        }
        String seatNumber = seatId.substring(1);
        try {
            int seat = Integer.parseInt(seatNumber);
            return seat >= FIRST_SEAT && seat <= LAST_SEAT;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
