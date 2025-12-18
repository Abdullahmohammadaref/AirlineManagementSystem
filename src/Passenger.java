import java.time.LocalDate;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents passenger Person
 */
public class Passenger extends Person{
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniquePassengerID = new AtomicInteger(0);
    private final Integer id = uniquePassengerID.getAndIncrement();
    /// array list of bookings that are a composition of this class objects.
    private final List<Booking> bookings = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, Booking> bookingsMap = new HashMap<>();

    public Passenger(String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate) {
        super(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate);
    }

    /**
     * Create new Booking and adds it to the {@link #bookings} and {@link #bookingsMap} then returns the added Booking:
     */
    public Booking addBooking(String bookingReference, CommercialFlightInstance flightInstance, Fare fare, Seat seat, Double pricePaid) {
        Booking booking = searchBooking("bookingReference", bookingReference);
        if (booking == null) {
            Booking newBooking = new Booking(bookingReference, this, flightInstance, fare, seat, pricePaid);
            bookings.add(newBooking);
            bookingsMap.put("id:"+newBooking.getId(), newBooking);
            bookingsMap.put("name:"+newBooking.getBookingReference().toLowerCase(), newBooking);
            return newBooking;
        } else {
            return null;
        }
    }

    /**
     * Delete a Booking from the Passenger by removing it from {@link #bookings} and {@link #bookingsMap} then returns the removed Booking:
     */
    public Booking removeBooking(Booking booking) {
        this.bookings.remove(booking);
        bookingsMap.remove("id:"+booking.getId());
        bookingsMap.remove("bookingReference:"+booking.getBookingReference().toLowerCase());
        return booking;
    }

    /**
     * Use method overloading and hash maps to search for and return a Seat object:
     */
    public Booking searchBooking(String attributeName, Integer attributeValue) {
        return bookingsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Booking searchBooking(String attributeName, String attributeValue) {
        return bookingsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }

    /// getters
    public Integer getId() {
        return id;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

}
