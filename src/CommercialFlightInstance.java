import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

/**
 * Represents a commercial flight instance for a commercial flight.
 * This is a composition of the CommercialFlight class
 */
public class CommercialFlightInstance extends FlightInstance {
    /// array list of fares that are a composition of this class objects.
    private final List<Fare> fares = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, Fare> faresMap = new HashMap<>();
    private final CommercialFlight commercialFlight;

    public CommercialFlightInstance(CommercialAircraft aircraft, Double distanceKm, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime, CommercialFlight commercialFlight) {
        super(aircraft, distanceKm, departureDateTime, arrivalDateTime, FlightInstanceType.COMMERCIAL);
        this.commercialFlight = commercialFlight;
    }

    /**
     * Create new Fare and adds it to the {@link #fares} and {@link #faresMap} then returns the added Fare:
     */
    public Fare addFare(String name, Boolean accessToLounge, Double baggageAllowance, Double carryOnAllowance, Boolean isRefundable, Boolean accessToPriorityBoarding, Boolean freeMealIncluded, Cabin cabin) {
        Fare fare = searchFare("name", name);
        if (fare == null) {
            Fare newFare = new Fare(name, accessToLounge, baggageAllowance, carryOnAllowance, isRefundable, accessToPriorityBoarding, freeMealIncluded, cabin, this);
            fares.add(newFare);
            faresMap.put("id:"+newFare.getId(), newFare);
            faresMap.put("name:"+newFare.getName().toLowerCase(), newFare);
            return newFare;
        } else {
            return null;
        }
    }

    /**
     * Delete a Fare from the cabin by removing it from {@link #fares} and {@link #faresMap} then returns the removed Fare:
     */
    public Fare removeFare(Fare fare) {
        fares.remove(fare);
        faresMap.remove("id:"+fare.getId());
        faresMap.remove("name:"+fare.getName().toLowerCase());
        return fare;
    }

    /**
     * Use method overloading and hash maps to search for and return a Fare object:
     */
    public Fare searchFare(String attributeName, Integer attributeValue) {
        return faresMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Fare searchFare(String attributeName, String attributeValue){
        return faresMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }

    /// getters and toString
    public List<Fare> getFares() {
        return fares;
    }

    public CommercialFlight getCommercialFlight() {
        return commercialFlight;
    }

    @Override
    public String toString() {
        return id + ":" + commercialFlight;
    }
}
