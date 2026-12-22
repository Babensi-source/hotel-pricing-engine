import com.sleepyhollow.Booking;
import com.sleepyhollow.Guest;
import com.sleepyhollow.Hotel;
import com.sleepyhollow.Room;
import java.time.LocalDate;
import java.time.Year;

/** Dependency-free baseline behavior checks for the Sleepy Hollow Inn project. */
public class SmokeTest {
    private static int checks = 0;

    private static void check(boolean ok, String description) {
        checks++;
        if (!ok) throw new AssertionError(description);
    }

    private static void price(double expected, double actual, String description) {
        check(Math.abs(expected - actual) < .001, description + ": expected " + expected + ", got " + actual);
    }

    private static void rejects(Class<? extends Throwable> expected, Runnable action, String description) {
        checks++;
        try {
            action.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) return;
            throw new AssertionError(description + ": got " + t, t);
        }
        throw new AssertionError(description + ": exception not thrown");
    }

    private static Guest guest() {
        return new Guest("Test Guest", "test@example.org", "1234");
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();
        Hotel hotel = new Hotel("Test Inn");
        Room single = new Room(101, "SINGLE");
        Room doubleRoom = new Room(201, "DOUBLE");
        hotel.addRoom(single);
        hotel.addRoom(doubleRoom);

        rejects(IllegalArgumentException.class, () -> hotel.addRoom(new Room(101, "SINGLE")), "duplicate room number");
        rejects(IllegalArgumentException.class,
            () -> hotel.createBooking(guest(), new Room(333, "SUITE"), today.plusDays(4), today.plusDays(6)), "outside inventory");
        rejects(IllegalArgumentException.class,
            () -> hotel.createBooking(guest(), single, today.plusDays(1), today.plusDays(1)), "zero-night stay");
        rejects(IllegalArgumentException.class,
            () -> hotel.createBooking(guest(), single, today.minusDays(1), today.plusDays(1)), "past check-in");

        LocalDate future = today.plusDays(20);
        Booking first = hotel.createBooking(guest(), single, future, future.plusDays(2));
        Booking adjacent = hotel.createBooking(guest(), single, future.plusDays(2), future.plusDays(4));
        check(adjacent.getStatus().equals("PENDING"), "adjacent checkout/check-in allowed");
        rejects(IllegalStateException.class,
            () -> hotel.createBooking(guest(), single, future.plusDays(1), future.plusDays(3)), "overlapping booking prevented");
        hotel.confirmBooking(first);
        rejects(IllegalStateException.class, () -> hotel.checkIn(first), "premature check-in rejected");

        Hotel lifecycle = new Hotel("Lifecycle Inn");
        Room sameDayRoom = new Room(111, "SINGLE");
        lifecycle.addRoom(sameDayRoom);
        Guest oneStayGuest = guest();
        Booking stay = lifecycle.createBooking(oneStayGuest, sameDayRoom, today, today.plusDays(1));
        lifecycle.confirmBooking(stay);
        lifecycle.checkIn(stay);
        check(stay.getStatus().equals("CHECKED_IN"), "check-in transition");
        lifecycle.checkOut(stay);
        check(stay.getStatus().equals("CHECKED_OUT"), "checkout transition");
        check(lifecycle.getActiveBookings().isEmpty(), "completed stay not active");
        check(oneStayGuest.getLoyaltyLevel().equals("REGULAR"), "one stay remains regular");

        Hotel loyaltyInn = new Hotel("Loyalty Inn");
        Guest loyal = guest();
        for (int i = 0; i < 3; i++) {
            Room room = new Room(300 + i, "SINGLE");
            loyaltyInn.addRoom(room);
            Booking booking = loyaltyInn.createBooking(loyal, room, today, today.plusDays(1));
            loyaltyInn.confirmBooking(booking);
            loyaltyInn.checkIn(booking);
            loyaltyInn.checkOut(booking);
        }
        check(loyal.getLoyaltyLevel().equals("SILVER"), "silver after third completed booking");
        Room finalRoom = new Room(305, "SINGLE");
        loyaltyInn.addRoom(finalRoom);
        // Next April 1 at least one full calendar year in the future.
        LocalDate april = LocalDate.of(today.getYear() + 2, 4, 1);
        Booking discounted = loyaltyInn.createBooking(loyal, finalRoom, april, april.plusDays(2));
        price(152.0, discounted.getTotalPrice(), "silver discount on fourth booking");

        Hotel prices = new Hotel("Pricing Inn");
        Room lowRoom = new Room(401, "SINGLE");
        prices.addRoom(lowRoom);
        LocalDate dec = LocalDate.of(today.getYear() + 2, 12, 10);
        Booking low21 = prices.createBooking(guest(), lowRoom, dec, dec.plusDays(21));
        price(1142.40, low21.getTotalPrice(), "21-night low-season price");
        int leapYear = today.getYear() + 1;
        while (!Year.isLeap(leapYear)) leapYear++;
        LocalDate leapDay = LocalDate.of(leapYear, 2, 29);
        Booking feb29 = prices.createBooking(guest(), lowRoom, leapDay, leapDay.plusDays(1));
        price(80.00, feb29.getTotalPrice(), "February 29 is regular season");
        Room strict = new Room(402, "SUITE");
        prices.addRoom(strict);
        Booking strictBooking = prices.createBooking(guest(), strict, today.plusDays(10), today.plusDays(13));
        prices.confirmBooking(strictBooking);
        price(0.0, prices.cancelBooking(strictBooking), "strict policy no refund within 14 days");

        Hotel cancellation = new Hotel("Cancellation Inn");
        Room moderate = new Room(501, "DOUBLE");
        cancellation.addRoom(moderate);
        Booking moderateBooking = cancellation.createBooking(guest(), moderate, today.plusDays(5), today.plusDays(8));
        cancellation.confirmBooking(moderateBooking);
        price(moderateBooking.getTotalPrice() * 0.5, cancellation.cancelBooking(moderateBooking), "moderate policy 5-day notice");

        // Currency rounding at an exact half-cent boundary (50% of $2,180.25).
        // This isolated fixture uses the public setter to exercise a cent-precision amount.
        Room moderateForRounding = new Room(502, "DOUBLE");
        cancellation.addRoom(moderateForRounding);
        Booking roundingBooking = cancellation.createBooking(guest(), moderateForRounding,
                today.plusDays(5), today.plusDays(8));
        roundingBooking.setTotalPrice(2180.25);
        cancellation.confirmBooking(roundingBooking);
        price(1090.13, cancellation.cancelBooking(roundingBooking), "half-cent refund rounds up");
        check(roundingBooking.getStatus().equals("CANCELLED"), "rounded refund still cancels booking");

        System.out.println("PASS: " + checks + " behavior checks");
    }
}
