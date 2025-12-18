import java.time.LocalDate;

/**
 * Represents a pilot employee.
 */
public class Pilot extends Employee {
    private String licenceNumber;
    private Integer flightHours;

    public Pilot(String licenceNumber, Integer flightHours, String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate, Integer salary) {
        super(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
        this.licenceNumber = licenceNumber;
        this.flightHours = flightHours;
    }

    ///getters and setters
    public String getLicenceNumber() {
        return licenceNumber;
    }

    public Integer getFlightHours() {
        return flightHours;
    }

    public void setLicenseNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public void setFlightHours(Integer flightHours) {
        this.flightHours = flightHours;
    }

}
