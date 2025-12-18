import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a Flight
 */
public abstract class Flight {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    protected static final AtomicInteger uniqueId = new AtomicInteger(0);
    protected final Integer id = uniqueId.getAndIncrement();
    protected String number;
    protected Airport departureAirport;
    protected Airport arrivalAirport;
    protected final FlightType flightType;
    /// storing unique attribute values as keys to the object to faster access when querying.
    protected final HashMap<String, FlightInstance> flightInstancesMap = new HashMap<>();
    /// array list of flight instances that are a composition of this class objects.
    protected final List<FlightInstance> flightInstances = new ArrayList<>();


    public Flight(String number, Airport departureAirport, Airport arrivalAirport, FlightType flightType) {
        this.number = number;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.flightType =  flightType;
    }

    /**
     * An abstract method for getting a specific list of flightInstances.
     * @return {@code List<Flight>}
     */
    protected abstract List getFlightInstances();

    /**
     * Use method overloading and hash maps to search for and return a Flight object:
     */
    public FlightInstance searchFlightInstance(String attributeName, Integer attributeValue) {
        return flightInstancesMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }

    ///getters, setters, and toString
    public Integer getId() {
        return id;
    }

    public FlightType getFlightType() {
        return flightType;
    }

    public String getNumber() {
        return number;
    }

    public Airport getDepartureAirport() {
        return departureAirport;
    }

    public Airport getArrivalAirport() {
        return arrivalAirport;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setDepartureAirport(Airport departureAirport) {
        this.departureAirport = departureAirport;
    }

    public void setArrivalAirport(Airport arrivalAirport) {
        this.arrivalAirport = arrivalAirport;
    }

    @Override
    public String toString() {
        return number;
    }

}
