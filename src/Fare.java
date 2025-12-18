import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a fare of a CommercialFlightInstance.
 * This class is a composition of the CommercialFlightInstance class.
 */
public class Fare {
    /// storing unique attribute values as keys to the object to faster access when querying.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    private  Boolean accessToLounge;
    private Double baggageAllowanceInKg;
    private Double CarryOnAllowanceInKg;
    private Boolean isRefundable;
    private Boolean AccessToPriorityBoarding;
    private Boolean freeMealIncluded;
    private Cabin cabin;
    private final CommercialFlightInstance flightInstance;

    public Fare(String name, Boolean accessToLounge, Double baggageAllowanceInKg, Double CarryOnAllowanceInKg, Boolean isRefundable, Boolean AccessToPriorityBoarding, Boolean freeMealIncluded, Cabin cabin, CommercialFlightInstance flightInstance) {
        this.name = name;
        this.baggageAllowanceInKg = baggageAllowanceInKg;
        this.CarryOnAllowanceInKg = CarryOnAllowanceInKg;
        this.accessToLounge = accessToLounge;
        this.isRefundable = isRefundable;
        this.AccessToPriorityBoarding = AccessToPriorityBoarding;
        this.freeMealIncluded = freeMealIncluded;
        this.cabin = cabin;
        this.flightInstance = flightInstance;

    }

    /// getters and setters
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Boolean isAccessToLounge() {
        return accessToLounge;
    }

    public Double getBaggageAllowanceInKg() {
        return baggageAllowanceInKg;
    }

    public Double getCarryOnAllowanceInKg() {
        return CarryOnAllowanceInKg;
    }

    public Boolean isRefundable() {
        return isRefundable;
    }

    public Boolean isAccessToPriorityBoarding() {
        return AccessToPriorityBoarding;
    }

    public Boolean isFreeMealIncluded() {
        return freeMealIncluded;
    }

    public Cabin getCabin() {
        return cabin;
    }

    public CommercialFlightInstance getFlightInstance() {
        return flightInstance;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAccessToLounge(Boolean accessToLounge) {
        this.accessToLounge = accessToLounge;
    }

    public void setBaggageAllowanceInKg(Double baggageAllowanceInKg) {
        this.baggageAllowanceInKg = baggageAllowanceInKg;
    }

    public void setCarryOnAllowanceInKg(Double carryOnAllowanceInKg) {
        CarryOnAllowanceInKg = carryOnAllowanceInKg;
    }

    public void setRefundable(Boolean refundable) {
        isRefundable = refundable;
    }

    public void setAccessToPriorityBoarding(Boolean accessToPriorityBoarding) {
        AccessToPriorityBoarding = accessToPriorityBoarding;
    }

    public void setFreeMealIncluded(Boolean freeMealIncluded) {
        this.freeMealIncluded = freeMealIncluded;
    }

    public void setCabin(Cabin cabin) {
        this.cabin = cabin;
    }

    @Override
    public String toString() {
        return name;
    }
}
