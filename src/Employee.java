import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents an employee
 */
public abstract class Employee extends Person {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    protected static final AtomicInteger uniqueEmployeeID = new AtomicInteger(1);
    protected final Integer id = uniqueEmployeeID.getAndIncrement();
    protected Integer salary;

    public Employee(String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate, Integer salary) {
        super(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate);
        this.salary = salary;
    }

    ///getters and setters
    public Integer getId() {
        return id;
    }

    public Integer getSalary() {
        return salary;
    }

    public void setSalary(Integer salary) {
        this.salary = salary;
    }

}
