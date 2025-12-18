import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Represents a commercial aircraft
 */
public class CommercialAircraft extends Aircraft {
    private Integer passengersCapacity = 0;
    private Integer crewCapacity;
    private Integer maxOverheadBaggageWeightKg;
    private Integer maxCheckedBaggageweightKg;
    /// array list of cabins that are a composition of this class objects.
    private final List<Cabin> cabins = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, Cabin> cabinsMap = new HashMap<>();

    public CommercialAircraft(Model model, Airport currentAirport, Integer crewCapacity, Integer maxOverheadBaggageWeightKg, Integer maxCheckedBaggageweightKg) {
        super(model, currentAirport, AircraftType.COMMERCIAL);
        this.crewCapacity = crewCapacity;
        this.maxOverheadBaggageWeightKg = maxOverheadBaggageWeightKg;
        this.maxCheckedBaggageweightKg = maxCheckedBaggageweightKg;
    }

    /**
     * Create new Cabin and adds it to the {@link #cabins} and {@link #cabinsMap} then returns the added Cabin:
     */
    public Cabin addCabin(String name, Boolean hasInFlightEntertainment, Boolean hasWiFi, Boolean hasPowerOutlets) {
        Cabin cabin = searchCabin("name", name);
        if (cabin == null) {
            Cabin newCabin = new Cabin(name, hasInFlightEntertainment, hasWiFi, hasPowerOutlets, this);
            cabins.add(newCabin);
            cabinsMap.put("id:"+newCabin.getId(), newCabin);
            cabinsMap.put("name:"+newCabin.getName().toLowerCase(), newCabin);
            return newCabin;
        } else {
            return null;
        }
    }

    /**
     * Delete a Cabin by removing it from {@link #cabins} and {@link #cabinsMap} then returns the removed Cabin:
     */
    public Cabin removeCabin(Cabin cabin) {
        this.cabins.remove(cabin);
        cabinsMap.remove("id:"+cabin.getId());
        cabinsMap.remove("name:"+cabin.getName().toLowerCase());
        return cabin;
    }

    /**
     * Use method overloading and hash maps to search for and return a Cabin object:
     */
    public Cabin searchCabin(String attributeName, Integer attributeValue) {
        return cabinsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Cabin searchCabin(String attributeName, String attributeValue){
        return cabinsMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }

    /// getters and setters
    public Integer getPassengersCapacity() {
        return passengersCapacity;
    }

    public Integer getCrewCapacity() {
        return crewCapacity;
    }

    public Integer getMaxOverheadBaggageWeightKg() {
        return maxOverheadBaggageWeightKg;
    }

    public Integer getMaxCheckedBaggageweightKg() {
        return maxCheckedBaggageweightKg;
    }

    public List<Cabin> getCabins() {
        return cabins;
    }

    public void setCrewCapacity(Integer crewCapacity) {
        this.crewCapacity = crewCapacity;
    }

    public void setMaxOverheadBaggageWeightKg(Integer maxOverheadBaggageWeightKg) {
        this.maxOverheadBaggageWeightKg = maxOverheadBaggageWeightKg;
    }

    public void setMaxCheckedBaggageweightKg(Integer maxCheckedBaggageweightKg) {
        this.maxCheckedBaggageweightKg = maxCheckedBaggageweightKg;
    }

}
