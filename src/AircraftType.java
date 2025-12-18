/**
 * This enum is used to distinguish between the children of Aircraft objects (CommercialAircraft & CargoAircraft).
 * <br>
 * This is an alternative in some cases to using {@code instanceof} or catching {@code ClassCastExceptions}.
 */
public enum AircraftType {
    COMMERCIAL("Commercial"),
    CARGO("Cargo"),
    ;

    private final String aircraftType;
    AircraftType(String aircraftType) {
        this.aircraftType = aircraftType;
    }

    @Override
    public String toString() {
        return aircraftType;
    }
}
