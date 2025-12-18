import java.time.LocalDateTime;

/**
 * Represents a cargo flight instance for a cargo flight
 * This is a composition of the CargoFlight class
 */
public class CargoFlightInstance extends FlightInstance {
    private final CargoFlight cargoFlight;

    public CargoFlightInstance(CargoAircraft aircraft, Double distanceKm, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime, CargoFlight cargoFlight) {
        super(aircraft, distanceKm, departureDateTime, arrivalDateTime, FlightInstanceType.CARGO);
        this.cargoFlight = cargoFlight;
    }
    /// getter
    public CargoFlight getCargoFlight() {
        return cargoFlight;
    }

}

