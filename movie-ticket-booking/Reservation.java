import java.util.List;

public class Reservation {
    private final String confirmationId;
    private final ShowTime showTime;
    private final List<String> seatIds;

    public Reservation(String confirmationId, ShowTime showTime, List<String> seatIds) {
        if (confirmationId == null || confirmationId.isBlank()) {
            throw new IllegalArgumentException("Confirmation id is required");
        }
        if (showTime == null) {
            throw new IllegalArgumentException("ShowTime is required");
        }
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Seat list is required");
        }
        this.confirmationId = confirmationId;
        this.showTime = showTime;
        this.seatIds = List.copyOf(seatIds);
    }

    public String getConfirmationId() {
        return confirmationId;
    }

    public ShowTime getShowTime() {
        return showTime;
    }

    public List<String> getSeatIds() {
        return List.copyOf(seatIds);
    }
}
