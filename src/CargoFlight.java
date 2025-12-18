import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a cargo flight.
 */
public class CargoFlight extends Flight {

    public CargoFlight(String number, Airport departureAirport, Airport arrivalAirport) {
        super(number, departureAirport, arrivalAirport, FlightType.CARGO);
    }

    /// Returns a list of only CargoFlightInstance objects.
    @Override
    public List<CargoFlightInstance> getFlightInstances(){
        List<CargoFlightInstance> cargoFlightInstances = new ArrayList<>();
        for(FlightInstance flightInstance : flightInstances){
            if(flightInstance.flightInstanceType.equals(FlightInstanceType.CARGO)){
                cargoFlightInstances.add((CargoFlightInstance) flightInstance);
            }
        }
        return cargoFlightInstances;
    }


    /// Create new CargoFlightInstance and adds it to the {@link #flightInstances} and {@link #flightInstancesMap} then returns the added CargoFlightInstance:
    public CargoFlightInstance addCargoFlightInstance(CargoAircraft aircraft, Double distanceKm, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime) {
        CargoFlightInstance cargoFlightInstance = new CargoFlightInstance(aircraft,  distanceKm, departureDateTime, arrivalDateTime, this );
        flightInstances.add(cargoFlightInstance);
        flightInstancesMap.put("id:"+cargoFlightInstance.getId(), cargoFlightInstance);

        return cargoFlightInstance;
    }


    /// Delete a CargoFlightInstance by removing it from {@link #flightInstances} and {@link #flightInstancesMap} then returns the removed CargoFlightInstance:
    public CargoFlightInstance removeCargoFlightInstance(CargoFlightInstance cargoFlightInstance) {
        flightInstances.remove(cargoFlightInstance);
        super.flightInstancesMap.remove("id:"+cargoFlightInstance.getId());

        return cargoFlightInstance;
    }

}
