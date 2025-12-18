import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a language.
 */
public class Language {
    // Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;

    public Language(String name) {
        this.name = name;
    }

    /// getters, setters and toString
    public Integer getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
