import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a booking for a Passenger.
 * <br>
 * This Class is a composition of the Passenger class.
 */
public class Booking {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String bookingReference;
    private final Passenger passenger;
    private CommercialFlightInstance commercialFlightInstance;
    private Fare fare;
    private Seat currentSeat;
    private Double pricePaid;

    public Booking(String bookingReference, Passenger passenger, CommercialFlightInstance commercialFlightInstance, Fare fare, Seat currentSeat, Double pricePaid) {
        this.bookingReference = bookingReference;
        this.passenger = passenger;
        this.commercialFlightInstance = commercialFlightInstance;
        this.fare = fare;
        this.currentSeat = currentSeat;
        this.pricePaid = pricePaid;
    }

    ///getters, setters, and toString
    public Integer getId() {
        return id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public CommercialFlightInstance getCommercialFlightInstance() {
        return commercialFlightInstance;
    }

    public Fare getFare() {
        return fare;
    }

    public Seat getCurrentSeat() {
        return currentSeat;
    }

    public Double getPricePaid() {
        return pricePaid;
    }

    public void setPricePaid(Double pricePaid) {
        this.pricePaid = pricePaid;
    }

    public void setCommercialFlightInstance (CommercialFlightInstance commercialFlightInstance) {
        this.commercialFlightInstance = commercialFlightInstance;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public void setFare(Fare fare) {
        this.fare = fare;
    }

    public void setCurrentSeat(Seat currentSeat) {
        this.currentSeat = currentSeat;
    }

    @Override
    public String toString() {
        return bookingReference;
    }
}
