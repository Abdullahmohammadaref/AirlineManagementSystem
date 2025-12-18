import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a model for a Manufacturer.
 * <br>
 * This Class is a composition of the Manufacturer class.
 */
public class Model {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    private final Manufacturer manufacturer;

    public Model(String name, Manufacturer manufacturer) {
        this.name = name;
        this.manufacturer = manufacturer;
    }

    ///getters, setters and toString
    public String getName() {
        return name;
    }
    public Manufacturer getManufacturer() {
        return manufacturer;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Integer getId() {
        return id;
    }

    @Override
    public String toString() {
        return manufacturer.getName() + name;
    }


}

