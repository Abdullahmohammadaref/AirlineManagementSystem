/**
 * This enum is used to distinguish between the children of FlightInstance objects (CommercialFlightInstance & CargoFlightInstance).
 * <br>
 * This is an alternative in some cases to using {@code instanceof} or catching {@code ClassCastExceptions}.
 */
public enum FlightInstanceType {
    COMMERCIAL("Commercial"),
    CARGO("Cargo"),
    ;

    private final String flightInstanceType;
    FlightInstanceType(String flightInstanceType) {
        this.flightInstanceType = flightInstanceType;
    }

    @Override
    public String toString() {
        return flightInstanceType;
    }
}

