import java.time.LocalDate;

/**
 * Represents a flight attendant employee.
 */
public class FlightAttendant extends Employee {
    private Integer yearsOfExperience;
    private Boolean isCertifiedInFirstAid;

    public FlightAttendant(Integer yearsOfExperience, Boolean isCertifiedInFirstAid, String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate, Integer salary) {
        super(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
        this.yearsOfExperience = yearsOfExperience;
        this.isCertifiedInFirstAid = isCertifiedInFirstAid;
    }

    ///getters and setters
    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public Boolean isCertifiedInFirstAid() {
        return isCertifiedInFirstAid;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public void setCertifiedInFirstAid(Boolean certifiedInFirstAid) {
        isCertifiedInFirstAid = certifiedInFirstAid;
    }



}
