/**
 * This enum is used to distinguish between the children of Flight objects (CommercialFlight & CargoFlight).
 * <br>
 * This is an alternative in some cases to using {@code instanceof} or catching {@code ClassCastExceptions}.
 */
public enum FlightType {
    COMMERCIAL("Commercial"),
    CARGO("Cargo"),
    ;

    private final String flightType;
    FlightType(String flightType) {
        this.flightType = flightType;
    }

    @Override
    public String toString() {
        return flightType;
    }
}
