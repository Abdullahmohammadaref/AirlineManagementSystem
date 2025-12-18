import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents an Aircraft.
 */
public abstract class Aircraft {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    protected static final AtomicInteger uniqueId = new AtomicInteger(0);
    protected final Integer id = uniqueId.getAndIncrement();
    protected Model model;
    protected Airport currentAirport;
    protected final AircraftType  aircraftType;

    public Aircraft(Model model, Airport currentAirport, AircraftType aircraftType ) {
        this.model = model;
        this.currentAirport = currentAirport;
        this.aircraftType = aircraftType;
    }

    ///getters, setters, and toString
    public AircraftType getAircraftType() {
        return aircraftType;
    }

    public Model getModel() {
        return model;
    }

    public Airport getCurrentAirport() {
        return currentAirport;
    }

    public Integer getId() {
        return id;
    }

    public void setCurrentAirport(Airport currentAirport) {
        this.currentAirport = currentAirport;
    }

    public void setModel(Model model) {
        this.model = model;
    }

    @Override
    public String toString() {
        return id + ". " + model;
    }
}

