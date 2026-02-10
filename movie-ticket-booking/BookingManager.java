import java.util.List;

public class BookingManager {
    private final BookingSystem bookingSystem;

    public BookingManager() {
        this.bookingSystem = new BookingSystem();
    }

    public BookingManager(List<Theatre> theatres) {
        this.bookingSystem = new BookingSystem(theatres);
    }

    public BookingSystem getBookingSystem() {
        return bookingSystem;
    }
}