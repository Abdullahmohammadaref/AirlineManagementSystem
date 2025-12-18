import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a commercial flight.
 */
public class CommercialFlight extends Flight {

    public CommercialFlight(String number, Airport departureAirport, Airport arrivalAirport) {
        super(number, departureAirport, arrivalAirport, FlightType.COMMERCIAL);
    }

    /// Returns a list of only CommercialFlightInstance objects.
    @Override
    public List<CommercialFlightInstance> getFlightInstances() {
        List<CommercialFlightInstance> commercialFlightInstances = new ArrayList<>();
        for(FlightInstance flightInstance : flightInstances){
            if(flightInstance.flightInstanceType.equals(FlightInstanceType.COMMERCIAL)){
                commercialFlightInstances.add((CommercialFlightInstance) flightInstance);
            }
        }
        return commercialFlightInstances;
    }

    /**
     * Create new CommercialFlightInstance and adds it to the {@link #flightInstances} and {@link #flightInstancesMap} then returns the added CommercialFlightInstance:
     */
    public CommercialFlightInstance addCommercialFlightInstance(CommercialAircraft aircraft, Double distanceKm, LocalDateTime departureDate, LocalDateTime arrivalDate) {
        CommercialFlightInstance commercialFlightInstance = new CommercialFlightInstance(aircraft, distanceKm, departureDate, arrivalDate, this);
        super.flightInstances.add(commercialFlightInstance);
        super.flightInstancesMap.put("id:"+commercialFlightInstance.getId(), commercialFlightInstance);
        return commercialFlightInstance;
    }

    /**
     * Delete a CommercialFlightInstance by removing it from {@link #flightInstances} and {@link #flightInstancesMap} then returns the removed CommercialFlightInstance:
     */
    public CommercialFlightInstance removeCommercialFlightInstance(CommercialFlightInstance commercialFlightInstance) {
        super.flightInstances.remove(commercialFlightInstance);
        super.flightInstancesMap.remove("id:"+commercialFlightInstance.getId());
        return commercialFlightInstance;
    }


}
