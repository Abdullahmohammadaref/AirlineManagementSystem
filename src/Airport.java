import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents and airport.
 */
public class Airport {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(1);
    private final Integer id = uniqueId.getAndIncrement();
    private String code;
    private String name;
    private City city;


    public Airport(String name, String code, City city) {
        this.name = name;
        this.code = code;
        this.city = city;

    }

    /// getters, setters and toString
    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public City getCity() {
        return city;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCity(City city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return code;
    }
}

