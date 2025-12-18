import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a Flight instance for a Flight.
 */
public abstract class FlightInstance {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueFlightInstanceID = new AtomicInteger(0);
    protected final Integer id = uniqueFlightInstanceID.getAndIncrement();

    protected LocalDateTime departureDateTime;
    protected LocalDateTime arrivalDateTime;
    protected Aircraft aircraft;
    protected Double distanceKm;
    protected final FlightInstanceType flightInstanceType;


    public FlightInstance(Aircraft aircraft, Double distanceKm, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime,  FlightInstanceType flightInstanceType) {
        this.departureDateTime = departureDateTime;
        this.arrivalDateTime = arrivalDateTime;
        this.aircraft = aircraft;
        this.distanceKm = distanceKm;
        this.flightInstanceType = flightInstanceType;
    }

    ///getters and setters
    public FlightInstanceType getFlightInstanceType() {
        return flightInstanceType;
    }

    public LocalDateTime getDepartureDateTime() {
        return departureDateTime;
    }

    public LocalDateTime getArrivalDateTime() {
        return arrivalDateTime;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public Integer getId() {
        return id;
    }

    public void setDepartureDateTime(LocalDateTime departureDateTime) {
        this.departureDateTime = departureDateTime;
    }

    public void setArrivalDateTime(LocalDateTime arrivalDateTime) {
        this.arrivalDateTime = arrivalDateTime;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

}
