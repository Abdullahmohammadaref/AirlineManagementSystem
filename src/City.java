import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a city for a Country.
 * <br>
 * This Class is a composition of the Country class.
 */
public class City {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    private final Country country;

    public City(String name, Country country) {
        this.name = name;
        this.country = country;
    }

    ///getters, setters and toString
    public Integer getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public Country getCountry() {
        return country;
    }
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

}

