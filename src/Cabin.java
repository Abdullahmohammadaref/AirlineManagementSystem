import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a cabin inside a CommercialAircraft.
 * <br>
 * This Class is a composition of the CommercialAircraft class.
 */
public class Cabin {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    private Boolean hasInFlightEntertainment;
    private Boolean hasWiFi;
    private Boolean hasPowerOutlets;
    private final CommercialAircraft commercialAircraft;
    /// array list of seats that are a composition of this class objects.
    private final List<Seat> seats = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, Seat> seatsMap = new HashMap<>();

    public Cabin(String name, Boolean hasInFlightEntertainment, Boolean hasWiFi, Boolean hasPowerOutlets, CommercialAircraft commercialAircraft) {
        this.commercialAircraft = commercialAircraft;
        this.name = name;
        this.hasInFlightEntertainment = hasInFlightEntertainment;
        this.hasWiFi = hasWiFi;
        this.hasPowerOutlets = hasPowerOutlets;
    }

    ///Create new Seat and adds it to the {@link #seats} and {@link #seatsMap} then returns the added Seat:
    public Seat addSeat(Integer row, Character column) {
        Seat seat = searchSeat("name", row + "" + column);
        if (seat == null) {
            Seat newSeat = new Seat(row, column, this);
            seats.add(newSeat);
            seatsMap.put("id:"+newSeat.getId(), newSeat);
            seatsMap.put("rowAndColumn:"+String.valueOf(newSeat.getRow())+""+newSeat.getColumn(), newSeat);
            return newSeat;
        } else {
            return null;
        }
    }


    /// Delete a Seat from the cabin by removing it from {@link #seats} and {@link #seatsMap} then returns the removed Seat:

    public Seat removeSeat(Seat seat) {
        this.seats.remove(seat);
        seatsMap.remove("id:"+seat.getId());
        seatsMap.remove("rowAndColumn:"+String.valueOf(seat.getRow())+""+seat.getColumn());
        return seat;
    }


    /// Use method overloading and hash maps to search for and return a Seat object:

    public Seat searchSeat(String attributeName, Integer attributeValue) {
        return seatsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Seat searchSeat(String attributeName, String attributeValue){
        return seatsMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }

    ///getters, setters and toString

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CommercialAircraft getCommercialAircraft() {
        return commercialAircraft;
    }

    public Boolean isHasInFlightEntertainment() {
        return hasInFlightEntertainment;
    }

    public Boolean isHasWiFi() {
        return hasWiFi;
    }

    public Boolean isHasPowerOutlets() {
        return hasPowerOutlets;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHasInFlightEntertainment(Boolean hasInFlightEntertainment) {
        this.hasInFlightEntertainment = hasInFlightEntertainment;
    }

    public void setHasWiFi(Boolean hasWiFi) {
        this.hasWiFi = hasWiFi;
    }

    public void setHasPowerOutlets(Boolean hasPowerOutlets) {
        this.hasPowerOutlets = hasPowerOutlets;
    }

    @Override
    public String toString() {
        return name;
    }

}
