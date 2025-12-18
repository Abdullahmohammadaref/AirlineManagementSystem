/**
 * Represents a Cargo aircraft
 */
public class CargoAircraft extends Aircraft{
    private Double maxCargoWeightKg;

    public CargoAircraft(Model model, Airport currentAirport, Double maxCargoWeightKg) {
        super(model, currentAirport, AircraftType.CARGO);
        this.maxCargoWeightKg = maxCargoWeightKg;
    }

    /// getters and setters
    public Double getMaxCargoWeightKg() {
        return maxCargoWeightKg;
    }

    public void setMaxCargoWeightKg(Double maxCargoWeightKg) {
        this.maxCargoWeightKg = maxCargoWeightKg;
    }

}
