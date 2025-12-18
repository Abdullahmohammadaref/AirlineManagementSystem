import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a seat inside a Cabin.
 * <br>
 * This Class is a composition of the Cabin class.
 */
public class Seat {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private Integer row;
    private Character column;
    private final Cabin cabin;

    public Seat(Integer row, Character column, Cabin cabin) {
        this.row = row;
        this.column = column;
        this.cabin = cabin;
    }

    /// getters, setters and toString
    public Integer getRow() {
        return row;
    }

    public Character getColumn() {
        return column;
    }

    public Cabin getCabin() {
        return cabin;
    }

    public void setColumn(Character column) {
        this.column = column;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public String toString() {
        return row + "" + column;
    }

}
