import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

/**
 * <h3>Main class for the application containing:</h3>
 * <ul>
 *  <li>The {@link #main} method (entry point of the application).</li>
 *  <li>The {@link #mainPanel} and {@link #contentPanel}.</li>
 *  <li>Methods to navigate between panels.</li>
 *  <li>Hash maps and array lists storing all objects data (as well ass getters for these array lists).</li>
 *  <li>Methods for adding, removing and searching for objects.</li>
 *  <li>Methods for saving and loading data to/from .txt files.</li>
 * </ul>
*/
public class AirlineManagementSystem extends Component {
    private JPanel mainPanel;
        /// Panel for rendering all panels.
        private JPanel contentPanel;
            /// All Panels that render inside "contentPanel"
            private final MainMenu mainMenuForm = new MainMenu(this);
            private final Languages languagesForm = new Languages(this);
            private final Countries countriesForm= new Countries(this);
            private final Airports airportsForm = new Airports(this);
            private final Aircrafts aircraftsForm = new Aircrafts(this);
            private final Manufacturers manufacturersForm = new Manufacturers(this);
            private final CommercialAircrafts commercialAircraftsForm = new CommercialAircrafts(this);
            private final CargoAircrafts cargoAircraftsForm = new CargoAircrafts(this);
            private final FlightAttendants flightAttendatnsForm = new FlightAttendants(this);
            private final Pilots pilotsForm = new Pilots(this);
            private final Flights flightsForm = new Flights(this);
            private final Passengers passengersForm = new Passengers(this);
            private final CommercialFlights commercialFlightsForm = new CommercialFlights(this);
            private final CargoFlights  cargoFlightsForm = new CargoFlights(this);
            private final Employees employeesForm = new Employees(this);

            private Object currentForm;
            /// Stack for storing previously navigated panels(for the "Back" button functionality in panels).
            private final Stack<Object> previousForms= new Stack<>();

            /// Array lists for storing concrete class objects.
            private final List<Language> languages = new ArrayList<Language>();
            private final List<Country> countries = new ArrayList<>();
            private final List<Airport> airports = new ArrayList<>();
            private final List<Manufacturer> manufacturers = new ArrayList<>();
            private final List<Passenger> passengers = new ArrayList<>();
            private final List<FlightAttendant> flightAttendants = new ArrayList<>();
            private final List<Pilot> pilots = new ArrayList<>();

            /// Array lists for storing objects that are children of an abstract class.
            private final List<Aircraft> aircrafts = new ArrayList<>();
            private final List<Flight> flights = new ArrayList<>();

            private final HashMap<String,Language> languagesMap = new HashMap<>();
            private final HashMap<String,Country> countriesMap = new HashMap<>();
            private final HashMap<String, Airport> airportsMap = new HashMap<>();
            private final HashMap<String, Manufacturer> manufacturersMap = new HashMap<>();
            private final HashMap<String, Aircraft> aircraftsMap = new HashMap<>();
            private final HashMap<String, Flight> flightsMap = new HashMap<>();
            private final HashMap<String, Passenger> passengersMap = new HashMap<>();
            private final HashMap<String, Pilot> pilotsMap = new HashMap<>();
            private final HashMap<String, FlightAttendant> flightAttendantsMap = new HashMap<>();

            /// Data files
            private final File countriesFile = new File("countries.txt");
            private final File citiesFile = new File("cities.txt");
            private final File languagesFile = new File("languages.txt");
            private final File airportsFile = new File("airports.txt");
            private final File manufacturersFile = new File("manufacturers.txt");
            private final File modelsFile = new File("models.txt");
            private final File aircraftsFile = new File("aircrafts.txt");
            private final File cabinsFile = new File("cabins.txt");
            private final File seatsFile = new File("seats.txt");
            private final File flightsFile = new File("flights.txt");
            private final File flightsInstancesFile = new File("flightsInstances.txt");
            private final File faresFile = new File("fares.txt");
            private final File passengersFile = new File("passengers.txt");
            private final File bookingsFile = new File("bookings.txt");
            private final File pilotsFile = new File("pilots.txt");
            private final File flightAttendantsFile = new File("flightAttendants.txt");

            /// Autosave thread
            private final Thread autosaveThread;
            /// Lock for synchronizing autosave with other tasks (Adding, removing and updating objects)
            private final Object lock = new Object();


    /**
     * <h3>AirlineManagementSystem Constructor</h3>
     * <ul>
     *     <li>Initialize main frame and its attributes</li>
     *     <li>Start a thread that saves data every 30 seconds to the .txt files.</li>
     * </ul>
     */
    public AirlineManagementSystem() {
        JFrame frame = new JFrame("Airline Management System");
        frame.setSize(1920, 1080);
        frame.setContentPane(mainPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.pack();
        frame.setVisible(true);

        this.autosaveThread = new Thread(this::autosave);
        this.autosaveThread.start();

    }

    /**
     * Entry point of the application.
     */
    public static void main(String[] args) {

        // Initializing an entry point to the application
        AirlineManagementSystem airlineManagementSystem = new AirlineManagementSystem();

        // Loading the data from .txt files
        airlineManagementSystem.loadLanguages();
        airlineManagementSystem.loadCountriesAndCities();
        airlineManagementSystem.loadAirports();
        airlineManagementSystem.loadManufacturersAndModels();
        airlineManagementSystem.loadAircraftsAndCabinsAndSeats();
        airlineManagementSystem.loadFlightsAndFlightsInstancesAndFares();
        airlineManagementSystem.loadPassengersAndBookings();
        airlineManagementSystem.loadPilots();
        airlineManagementSystem.loadFlightAttendants();

        // Rendering the main menu panel
        airlineManagementSystem.setMainMenuPanel();
    }

    /**
     * A method running in the {@link #autosaveThread} that saves data to the .txt files every 30 seconds.
     * It runs an infinite loop that:
     *  <ol>
     *      <li>Wait 30 seconds.</li>
     *      <li>acquire the lock object (preventing other adding, removing and updating operations).</li>
     *      <li>Run the {@link #saveData} method</li>
     *  </ol>
     */
    private void autosave(){
        while(true){
            try {
                Thread.sleep(30000);
                synchronized (lock){
                    saveData();
                }
            } catch (InterruptedException ex){
                ex.printStackTrace();
            }
        }
    }


    /// Contains file writers that loops over Array lists of objects and saves their attributes in the relevant file (overwriting the contents of that file)

    private void saveData(){
        try{

            // Saving languages.
            FileWriter languagesFileWriter = new FileWriter(languagesFile);
            for(Language language:languages){
                languagesFileWriter.write(language.getId() + "," + language.getName() + "\n");
            }
            languagesFileWriter.close();

            // Saving countries and their cities (composition of countries).
            FileWriter countriesFileWriter = new FileWriter(countriesFile);
            FileWriter citiesFileWriter = new FileWriter(citiesFile);
            for(Country country : countries){
                try {
                    StringBuilder cities = new StringBuilder();
                    for(City city : country.getCities()){
                        cities.append(city.getId()).append(";");
                        citiesFileWriter.write(city.getId() + "," + city.getName() + "\n");
                    }
                    cities.deleteCharAt(cities.length() - 1);
                    countriesFileWriter.write(country.getId() + "," + country.getName() + "," + country.getNationality() + "," + country.getLanguage().getId() + "," + cities + "\n");
                } catch (StringIndexOutOfBoundsException e){
                    String cities = "";
                    countriesFileWriter.write(country.getId() + "," + country.getName() + "," + country.getNationality() + "," + country.getLanguage().getId() + "," + cities + "\n");
                }
            }
            countriesFileWriter.close();
            citiesFileWriter.close();

            // Saving airports.
            FileWriter airportsFileWriter = new FileWriter(airportsFile);
            for(Airport airport:airports){
                airportsFileWriter.write(airport.getId() + "," + airport.getCode() + "," + airport.getName() + "," + airport.getCity().getId() + "\n");
            }
            airportsFileWriter.close();

            // Saving manufacturers and their models (composition of manufacturers).
            FileWriter manufacturersFileWriter = new FileWriter(manufacturersFile);
            FileWriter modelsFileWriter = new FileWriter(modelsFile);
            for(Manufacturer manufacturer : manufacturers){
                try {
                    StringBuilder models = new StringBuilder();
                    for(Model model : manufacturer.getModels()){
                        models.append(model.getId()).append(";");
                        modelsFileWriter.write(model.getId() + "," + model.getName() + "\n");
                    }
                    models.deleteCharAt(models.length() - 1);
                    manufacturersFileWriter.write(manufacturer.getId() + "," + manufacturer.getName() + "," + models + "\n");
                } catch (StringIndexOutOfBoundsException e){
                    String models = "";
                    manufacturersFileWriter.write(manufacturer.getId() + "," + manufacturer.getName() + "," + models + "\n");
                }
            }
            manufacturersFileWriter.close();
            modelsFileWriter.close();

            // Saving aircrafts (commercial and cabin), aircraft's cabins (composition of CommercialAircraft), cabin's seats (composition of cabins).
            FileWriter aircraftsFileWriter = new FileWriter(aircraftsFile);
            FileWriter cabinsFileWriter = new FileWriter(cabinsFile);
            FileWriter seatsFileWriter = new FileWriter(seatsFile);
            for(Aircraft aircraft : aircrafts){
                if (aircraft.getAircraftType().equals(AircraftType.COMMERCIAL)){
                    CommercialAircraft commercialAircraft =  (CommercialAircraft) aircraft;
                    try {
                        StringBuilder cabins = new StringBuilder();
                        for(Cabin cabin : commercialAircraft.getCabins()){
                            try{
                                StringBuilder seats = new StringBuilder();
                                for(Seat seat : cabin.getSeats()){
                                    seats.append(seat.getId()).append(";");
                                    seatsFileWriter.write(seat.getId() + "," + seat.getRow() + "," + seat.getColumn() + "\n");
                                }
                                seats.deleteCharAt(seats.length() - 1);
                                cabinsFileWriter.write(cabin.getId() + "," + cabin.getName() + "," + cabin.isHasInFlightEntertainment() + "," + cabin.isHasWiFi() + "," + cabin.isHasPowerOutlets() + "," + seats + "\n");
                            } catch (StringIndexOutOfBoundsException e){
                                String seats = "";
                                cabinsFileWriter.write(cabin.getId() + "," + cabin.getName() + "," + cabin.isHasInFlightEntertainment() + "," + cabin.isHasWiFi() + "," + cabin.isHasPowerOutlets() + "," + seats + "\n");
                            }
                            cabins.append(cabin.getId()).append(";");
                        }
                        cabins.deleteCharAt(cabins.length() - 1);
                        aircraftsFileWriter.write(commercialAircraft.getAircraftType() + "," + commercialAircraft.getId() + "," + commercialAircraft.getModel().getId() + "," + commercialAircraft.currentAirport.getId() + "," + commercialAircraft.getCrewCapacity() + "," + commercialAircraft.getMaxCheckedBaggageweightKg() + "," + commercialAircraft.getMaxOverheadBaggageWeightKg() + "," + cabins + "\n");
                    } catch (StringIndexOutOfBoundsException e){
                        String cabins = "";
                        aircraftsFileWriter.write(commercialAircraft.getAircraftType() + "," + commercialAircraft.getId() + "," + commercialAircraft.getModel().getId() + "," + commercialAircraft.currentAirport.getId() + "," + commercialAircraft.getCrewCapacity() + "," + commercialAircraft.getMaxCheckedBaggageweightKg() + "," + commercialAircraft.getMaxOverheadBaggageWeightKg() + "," + cabins + "\n");
                    }
                }else if (aircraft.getAircraftType().equals(AircraftType.CARGO)){
                    CargoAircraft cargoAircraft =  (CargoAircraft) aircraft;
                    aircraftsFileWriter.write(cargoAircraft.getAircraftType() + "," + cargoAircraft.getId() + "," + cargoAircraft.getModel().getId() + "," + cargoAircraft.currentAirport.getId() + "," + cargoAircraft.getMaxCargoWeightKg() + "\n");
                } else {
                    continue;
                }

            }
            aircraftsFileWriter.close();
            cabinsFileWriter.close();
            seatsFileWriter.close();

            // Saving flights (commercial and cabin), flight's flightInstances (composition of Flight ), commercialFlight's fares (composition of CommercialFlight).
            FileWriter flightsFileWriter = new FileWriter(flightsFile);
            FileWriter flightsInstancesFileWriter = new FileWriter(flightsInstancesFile);
            FileWriter faresFileWriter = new FileWriter(faresFile);
            for(Flight flight : flights){
                if (flight.getFlightType().equals(FlightType.COMMERCIAL)){
                    CommercialFlight commercialFlight =  (CommercialFlight) flight;
                    try {
                        StringBuilder flightInstances = new StringBuilder();
                        for(CommercialFlightInstance flightInstance : commercialFlight.getFlightInstances()){
                            try{
                                StringBuilder fares = new StringBuilder();
                                for(Fare fare : flightInstance.getFares()){
                                    fares.append(fare.getId()).append(";");
                                    faresFileWriter.write(fare.getId() + "," + fare.getName() + "," + fare.getBaggageAllowanceInKg() + "," + fare.getCarryOnAllowanceInKg() + "," + fare.isAccessToLounge() + "," + fare.isRefundable() + "," + fare.isAccessToPriorityBoarding() + "," + fare.isFreeMealIncluded() + "," + fare.getCabin().getId() + "\n");
                                }
                                fares.deleteCharAt(fares.length() - 1);
                                flightsInstancesFileWriter.write(flightInstance.getFlightInstanceType() + "," + flightInstance.getId() + "," + flightInstance.getAircraft().getId() + "," + flightInstance.getDistanceKm() + "," + flightInstance.getDepartureDateTime() + "," + flightInstance.getArrivalDateTime() + "," + fares + "\n");
                            } catch (StringIndexOutOfBoundsException e){
                                String fares = "";
                                flightsInstancesFileWriter.write(flightInstance.getFlightInstanceType() + "," + flightInstance.getId() + "," + flightInstance.getAircraft().getId() + "," + flightInstance.getDistanceKm() + "," + flightInstance.getDepartureDateTime() + "," + flightInstance.getArrivalDateTime() + "," + fares + "\n");
                            }
                            flightInstances.append(flightInstance.getId()).append(";");
                        }
                        flightInstances.deleteCharAt(flightInstances.length() - 1);
                        flightsFileWriter.write(commercialFlight.getFlightType() + "," + commercialFlight.getId() + "," + commercialFlight.getNumber() + "," + commercialFlight.getDepartureAirport().getId() + "," + commercialFlight.getArrivalAirport().getId() + "," + flightInstances + "\n");
                    } catch (StringIndexOutOfBoundsException e){
                        String flightInstances = "";
                        flightsFileWriter.write(commercialFlight.getFlightType() + "," + commercialFlight.getId() + "," + commercialFlight.getNumber() + "," + commercialFlight.getDepartureAirport().getId() + "," + commercialFlight.getArrivalAirport().getId() + "," + flightInstances + "\n");
                    }
                }else if (flight.getFlightType().equals(FlightType.CARGO)){
                    CargoFlight cargoFlight =  (CargoFlight) flight;
                    try {
                        StringBuilder flightInstances = new StringBuilder();
                        for(CargoFlightInstance flightInstance : cargoFlight.getFlightInstances()){
                            flightsInstancesFileWriter.write(flightInstance.getFlightInstanceType() + "," + flightInstance.getId() + "," + flightInstance.getAircraft().getId() + "," + flightInstance.getDistanceKm() + "," + flightInstance.getDepartureDateTime() + "," + flightInstance.getArrivalDateTime() + "\n");
                            flightInstances.append(flightInstance.getId()).append(";");
                        }
                        flightInstances.deleteCharAt(flightInstances.length() - 1);
                        flightsFileWriter.write(cargoFlight.getFlightType() + "," + cargoFlight.getId() + "," + cargoFlight.getNumber() + "," + cargoFlight.getDepartureAirport().getId() + "," + cargoFlight.getArrivalAirport().getId() + "," + flightInstances + "\n");
                    } catch (StringIndexOutOfBoundsException e){
                        String flightInstances = "";
                        flightsFileWriter.write(cargoFlight.getFlightType() + "," + cargoFlight.getId() + "," + cargoFlight.getNumber() + "," + cargoFlight.getDepartureAirport().getId() + "," + cargoFlight.getArrivalAirport().getId() + "," + flightInstances + "\n");
                    }
                } else {
                    continue;
                }

            }
            flightsFileWriter.close();
            flightsInstancesFileWriter.close();
            faresFileWriter.close();

            // Saving passengers, passenger's bookings (composition of Passenger).
            FileWriter passengersFileWriter = new FileWriter(passengersFile);
            FileWriter bookingsFileWriter = new FileWriter(bookingsFile);
            for(Passenger passenger : passengers){
                try {
                    StringBuilder bookings = new StringBuilder();
                    for(Booking booking : passenger.getBookings()){
                        bookings.append(booking.getId()).append(";");
                        bookingsFileWriter.write(booking.getId() + "," + booking.getBookingReference() + "," + booking.getCommercialFlightInstance().getId() + "," + booking.getFare().getId() + "," + booking.getCurrentSeat().getId() + "," + booking.getPricePaid() + "\n");
                    }
                    bookings.deleteCharAt(bookings.length() - 1);
                    passengersFileWriter.write(passenger.getId() + "," + passenger.getFirstName() + "," + passenger.getLastName() + "," + passenger.getBirthDate() + "," + passenger.getPhoneNumber() + "," + passenger.getEmail() + "," + passenger.getPassportNumber() + "," + passenger.getPassportCountry().getId() + "," + bookings + "\n");
                } catch (StringIndexOutOfBoundsException e){
                    String bookings = "";
                    passengersFileWriter.write(passenger.getId() + "," + passenger.getFirstName() + "," + passenger.getLastName() + "," + passenger.getBirthDate() + "," + passenger.getPhoneNumber() + "," + passenger.getEmail() + "," + passenger.getPassportNumber() + "," + passenger.getPassportCountry().getId() + "," + bookings + "\n");
                }
            }
            passengersFileWriter.close();
            bookingsFileWriter.close();

            // saving pilots.
            FileWriter pilotsFileWriter = new FileWriter(pilotsFile);
            for(Pilot pilot:pilots){
                pilotsFileWriter.write(pilot.getId() + "," + pilot.getFirstName() + "," + pilot.getLastName() + "," + pilot.getPhoneNumber() + "," + pilot.getEmail() + "," + pilot.getPassportNumber() + "," +pilot.getPassportCountry().getId() + "," + pilot.getBirthDate() + "," + pilot.getSalary() + "," + pilot.getLicenceNumber() + "," + pilot.getFlightHours() + "\n");
            }
            pilotsFileWriter.close();
            // saving flightAttendants.
            FileWriter flightAttendantsFileWriter = new FileWriter(flightAttendantsFile);
            for(FlightAttendant flightAttendant:flightAttendants){
                flightAttendantsFileWriter.write(flightAttendant.getId() + "," + flightAttendant.getFirstName() + "," + flightAttendant.getLastName() + "," + flightAttendant.getPhoneNumber() + "," + flightAttendant.getEmail() + "," + flightAttendant.getPassportNumber() + "," + flightAttendant.getPassportCountry().getId() + "," + flightAttendant.getBirthDate() + "," + flightAttendant.getSalary() + "," + flightAttendant.getYearsOfExperience() + "," + flightAttendant.isCertifiedInFirstAid() + "\n");
            }
            flightAttendantsFileWriter.close();

        } catch (IOException ex){
            JOptionPane.showMessageDialog(contentPanel, "Error: data couldn't be automatically saved.");
        }
    }

    /**
     * The following methods are called in the correct order in the main method:
     * <ol>
     *     <li>{@link #loadLanguages}</li>
     *     <li>{@link #loadCountriesAndCities}</li>
     *     <li>{@link #loadAirports}</li>
     *     <li>{@link #loadManufacturersAndModels}</li>
     *     <li>{@link #loadAircraftsAndCabinsAndSeats}</li>
     *     <li>{@link #loadFlightsAndFlightsInstancesAndFares}</li>
     *     <li>{@link #loadPassengersAndBookings}</li>
     *     <li>{@link #loadPilots}</li>
     *     <li>{@link #loadFlightAttendants}</li>
     * </ol>
     * These methods scans its relevant .txt files line by line and creates an object of that line then saves it to the array lists and hash maps.
     */
    private void loadCountriesAndCities(){
        try(Scanner countriesScanner = new Scanner(countriesFile)){
            while(countriesScanner.hasNextLine()){
                String country = countriesScanner.nextLine();
                String[] countryAttributes = country.split(",", -1);
                String countryName = countryAttributes[1];
                String countryNationality = countryAttributes[2];
                String countryLanguageId = countryAttributes[3];
                Language countryLanguage = null;
                String countryCitiesIds = countryAttributes[4];

                for(Language language : languages){
                    if(language.getId().toString().equals(countryLanguageId)){
                        countryLanguage = language;
                        break;
                    }
                }

                Country newCountry = addNewCountry(countryName, countryNationality, countryLanguage);
                if (!countryCitiesIds.isEmpty()) {
                    try (Scanner citiesScanner = new Scanner(citiesFile)) {
                        while (citiesScanner.hasNextLine()) {
                            String city = citiesScanner.nextLine();
                            String[] cityAttributes = city.split(",");
                            String cityId = cityAttributes[0];
                            String cityName = cityAttributes[1];

                            String[] cityIdsArray = countryCitiesIds.split(";");
                            for (String cityIdNumber : cityIdsArray) {
                                if (cityId.equals(cityIdNumber)) {
                                    newCountry.addCity(cityName);
                                }
                            }
                        }
                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(contentPanel, "Error loading cities data from file.");
                    }
                }

            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading countries or cities data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadLanguages(){
        try(Scanner languagesScanner = new Scanner(languagesFile)){
            while(languagesScanner.hasNextLine()){
                String language = languagesScanner.nextLine();
                String[] languageAttributes = language.split(",");
                String languageName = languageAttributes[1];
                addNewLanguage(languageName);
            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading languages data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadAirports(){
        try(Scanner airportsScanner = new Scanner(airportsFile)){
            while(airportsScanner.hasNextLine()){
                String airport = airportsScanner.nextLine();
                String[] airportAttributes = airport.split(",");

                String airportCode = airportAttributes[1];
                String airportName = airportAttributes[2];
                String airportCityId = airportAttributes[3];

                City airportCity = null;
                for(Country country : countries){
                    City city = country.searchCity("id", airportCityId);
                    if(city != null){
                        airportCity = city;
                        break;
                    }
                }
                addNewAirport(airportCode, airportName, airportCity);
            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading Airports data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadManufacturersAndModels(){
        try(Scanner manufacturersScanner = new Scanner(manufacturersFile)){
            while(manufacturersScanner.hasNextLine()){
                String manufacturer = manufacturersScanner.nextLine();
                String[] manufacturerAttributes = manufacturer.split(",", -1);
                String manufacturerName = manufacturerAttributes[1];
                String manufacturerModelsIds = manufacturerAttributes[2];


                Manufacturer newManufacturer = addNewManufacturer(manufacturerName);
                if (!manufacturerModelsIds.isEmpty()) {
                    try (Scanner modelsScanner = new Scanner(modelsFile)) {
                        while (modelsScanner.hasNextLine()) {
                            String model = modelsScanner.nextLine();
                            String[] modelAttributes = model.split(",");
                            String modelId = modelAttributes[0];
                            String modelName = modelAttributes[1];

                            String[] modelIdsArray = manufacturerModelsIds.split(";");
                            for (String modelIdNumber : modelIdsArray) {
                                if (modelId.equals(modelIdNumber)) {
                                    newManufacturer.addModel(modelName);
                                }
                            }
                        }
                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(contentPanel, "Error loading models data from file.");
                    }
                }

            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading manufacturers or models data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadAircraftsAndCabinsAndSeats(){
        try(Scanner aircraftsScanner = new Scanner(aircraftsFile)){
            while(aircraftsScanner.hasNextLine()){
                String aircraft = aircraftsScanner.nextLine();
                String[] aircraftAttributes = aircraft.split(",", -1);
                if(aircraftAttributes[0].equals(AircraftType.COMMERCIAL.toString())){
                    String aircraftModelId = aircraftAttributes[2];
                    Model aircraftModel = null;
                    String aircraftCurrentAirportId = aircraftAttributes[3];
                    Airport aircraftCurrentAirport = null;
                    Integer aircraftCrewCapacity;
                    Integer aircraftMaxOverheadBaggageWeightKg;
                    Integer aircraftMaxCheckedBaggageweightKg;
                    try{
                        aircraftCrewCapacity = Integer.valueOf(aircraftAttributes[4]);
                        aircraftMaxOverheadBaggageWeightKg = Integer.valueOf(aircraftAttributes[5]);
                        aircraftMaxCheckedBaggageweightKg = Integer.valueOf(aircraftAttributes[6]);
                    } catch (NumberFormatException e){
                        continue;
                    }
                    String aircraftCabinsIds = aircraftAttributes[7];
                    for(Manufacturer manufacturer : manufacturers){
                        Model model = manufacturer.searchModel("id", aircraftModelId);
                        if(model != null){
                            aircraftModel = model;
                            break;
                        }
                    }
                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(aircraftCurrentAirportId)){
                            aircraftCurrentAirport = airport;
                            break;
                        }
                    }
                    CommercialAircraft newAircraft = addNewCommercialAircraft(aircraftModel, aircraftCurrentAirport, aircraftCrewCapacity, aircraftMaxOverheadBaggageWeightKg, aircraftMaxCheckedBaggageweightKg );
                    if (!aircraftCabinsIds.isEmpty()) {
                        try (Scanner cabinsScanner = new Scanner(cabinsFile)) {
                            while (cabinsScanner.hasNextLine()) {
                                String cabin = cabinsScanner.nextLine();
                                String[] cabinAttributes = cabin.split(",");
                                String cabinId = cabinAttributes[0];
                                String cabinName = cabinAttributes[1];
                                Boolean cabinHasInFlightEntertainment = Boolean.valueOf(cabinAttributes[2]);
                                Boolean cabinHasWiFi = Boolean.valueOf(cabinAttributes[3]);
                                Boolean cabinHasPowerOutlets = Boolean.valueOf(cabinAttributes[4]);
                                String cabinSeatsIds = cabinAttributes[5];

                                String[] cabinIdsArray = aircraftCabinsIds.split(";");
                                for (String cabinIdNumber : cabinIdsArray) {
                                    if (cabinId.equals(cabinIdNumber)) {
                                        Cabin newCabin = newAircraft.addCabin(cabinName, cabinHasInFlightEntertainment, cabinHasWiFi, cabinHasPowerOutlets);

                                        if (!cabinSeatsIds.isEmpty()) {
                                            try (Scanner seatsScanner = new Scanner(seatsFile)) {
                                                while (seatsScanner.hasNextLine()) {
                                                    String seat = seatsScanner.nextLine();
                                                    String[] seatAttributes = seat.split(",");
                                                    String seatId = seatAttributes[0];
                                                    Integer seatRow;
                                                    try {
                                                        seatRow = Integer.valueOf(seatAttributes[1]);
                                                    } catch(NumberFormatException e){
                                                        continue;
                                                    }
                                                    Character seatColumn = seatAttributes[2].charAt(0);

                                                    String[] seatIdsArray = cabinSeatsIds.split(";");
                                                    for (String seatIdNumber : seatIdsArray) {
                                                        if (seatId.equals(seatIdNumber)) {
                                                            newCabin.addSeat(seatRow, seatColumn);
                                                        }
                                                    }
                                                }
                                            } catch (IOException e) {
                                                JOptionPane.showMessageDialog(contentPanel, "Error loading Cabins data from file.");
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (IOException e) {
                            JOptionPane.showMessageDialog(contentPanel, "Error loading Cabins data from file.");
                        }
                    }
                } else if (aircraftAttributes[0].equals(AircraftType.CARGO.toString())){
                    String aircraftModelId = aircraftAttributes[2];
                    Model aircraftModel = null;
                    String aircraftCurrentAirportId = aircraftAttributes[3];
                    Airport aircraftCurrentAirport = null;
                    Double aircraftMaxCargoWeightKg;
                    try{
                        aircraftMaxCargoWeightKg = Double.valueOf(aircraftAttributes[4]);
                    } catch (NumberFormatException e){
                        continue;
                    }
                    for(Manufacturer manufacturer : manufacturers){
                        Model model = manufacturer.searchModel("id", aircraftModelId);
                        if(model != null){
                            aircraftModel = model;
                            break;
                        }
                    }
                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(aircraftCurrentAirportId)){
                            aircraftCurrentAirport = airport;
                            break;
                        }
                    }
                    addNewCargoAircraft(aircraftModel, aircraftCurrentAirport, aircraftMaxCargoWeightKg);
                } else {
                    continue;
                }

            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading aircrafts or Cabins data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadFlightsAndFlightsInstancesAndFares(){
        try(Scanner flightsScanner = new Scanner(flightsFile)){
            while(flightsScanner.hasNextLine()){
                String flight = flightsScanner.nextLine();
                String[] flightAttributes = flight.split(",", -1);
                if(flightAttributes[0].equals(FlightType.COMMERCIAL.toString())){
                    String flightNumber = flightAttributes[2];
                    String flightDepartureAirportId = flightAttributes[3];
                    Airport flightDepartureAirport = null;
                    String flightArrivalAirportId = flightAttributes[4];
                    Airport flightArrivalAirport = null;

                    String flightInstancesIds = flightAttributes[5];

                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(flightDepartureAirportId)){
                            flightDepartureAirport = airport;
                            break;
                        }
                    }

                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(flightArrivalAirportId)){
                            flightArrivalAirport = airport;
                            break;
                        }
                    }
                    CommercialFlight newFlight = addNewCommercialFlight(flightNumber, flightDepartureAirport, flightArrivalAirport);
                    if (!flightInstancesIds.isEmpty()) {
                        try (Scanner flightInstancesScanner = new Scanner(flightsInstancesFile)) {
                            while (flightInstancesScanner.hasNextLine()) {
                                String flightInstance = flightInstancesScanner.nextLine();
                                String[] flightInstanceAttributes = flightInstance.split(",", -1);
                                if(flightInstanceAttributes[0].equals(FlightInstanceType.COMMERCIAL.toString())) {
                                    String flightInstanceId = flightInstanceAttributes[1];
                                    String flightInstanceAircraftId = flightInstanceAttributes[2];
                                    CommercialAircraft flightInstanceAircraft = null;
                                    Double flightInstanceDistance;
                                    try {
                                        flightInstanceDistance = Double.valueOf(flightInstanceAttributes[3]);
                                    } catch (NumberFormatException e) {
                                        continue;
                                    }
                                    LocalDateTime flightInstanceDepartureDateTime;
                                    LocalDateTime flightInstanceArrivalDateTime;
                                    try {
                                        flightInstanceDepartureDateTime = LocalDateTime.parse(flightInstanceAttributes[4]);
                                        flightInstanceArrivalDateTime = LocalDateTime.parse(flightInstanceAttributes[5]);
                                    } catch (DateTimeParseException e) {
                                        continue;
                                    }
                                    String flightInstanceFaresIds = flightInstanceAttributes[6];
                                    try {
                                        for (Aircraft aircraft : aircrafts) {
                                            if (aircraft.getId().toString().equals(flightInstanceAircraftId)) {
                                                flightInstanceAircraft = (CommercialAircraft) aircraft;
                                                break;
                                            }
                                        }
                                    } catch (ClassCastException e) {
                                        continue;
                                    }
                                    String[] flightInstanceIdsArray = flightInstancesIds.split(";");
                                    for (String flightInstanceIdNumber : flightInstanceIdsArray) {
                                        if (flightInstanceId.equals(flightInstanceIdNumber)) {
                                            CommercialFlightInstance newFlightInstance = newFlight.addCommercialFlightInstance(flightInstanceAircraft, flightInstanceDistance, flightInstanceDepartureDateTime, flightInstanceArrivalDateTime);

                                            if (!flightInstanceFaresIds.isEmpty()) {
                                                try (Scanner faresScanner = new Scanner(faresFile)) {
                                                    while (faresScanner.hasNextLine()) {
                                                        String fare = faresScanner.nextLine();
                                                        String[] fareAttributes = fare.split(",");
                                                        String fareId = fareAttributes[0];
                                                        String fareName = fareAttributes[1];

                                                        Double fareBaggageAllowance;
                                                        Double fareCarryOnAllowance;
                                                        try {
                                                            fareBaggageAllowance = Double.valueOf(fareAttributes[2]);
                                                            fareCarryOnAllowance = Double.valueOf(fareAttributes[3]);
                                                        } catch (NumberFormatException e) {
                                                            continue;
                                                        }
                                                        Boolean fareAccessToLounge = Boolean.valueOf(fareAttributes[4]);
                                                        Boolean fareIsRefundable = Boolean.valueOf(fareAttributes[5]);
                                                        Boolean fareIsAccessToPriorityBoarding = Boolean.valueOf(fareAttributes[6]);
                                                        Boolean fareIsFreeMealIncluded = Boolean.valueOf(fareAttributes[7]);


                                                        String fareCabinId = fareAttributes[8];
                                                        Cabin fareCabin = null;

                                                        try {
                                                            for (Cabin cabin : flightInstanceAircraft.getCabins()) {
                                                                if (cabin.getId().toString().equals(fareCabinId)) {
                                                                    fareCabin = cabin;
                                                                    break;
                                                                }
                                                            }
                                                        } catch (NullPointerException e) {
                                                            continue;
                                                        }

                                                        String[] fareIdsArray = flightInstanceFaresIds.split(";");
                                                        for (String fareIdNumber : fareIdsArray) {
                                                            if (fareId.equals(fareIdNumber)) {
                                                                newFlightInstance.addFare(fareName, fareAccessToLounge, fareBaggageAllowance, fareCarryOnAllowance, fareIsRefundable, fareIsAccessToPriorityBoarding, fareIsFreeMealIncluded, fareCabin);
                                                            }
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    JOptionPane.showMessageDialog(contentPanel, "Error loading FlightInstances data from file.");
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    continue;
                                }


                            }
                        } catch (IOException e) {
                            JOptionPane.showMessageDialog(contentPanel, "Error loading FlightInstances data from file.");
                        }
                    }
                } else if (flightAttributes[0].equals(FlightType.CARGO.toString())){
                    String flightNumber = flightAttributes[2];
                    String flightDepartureAirportId = flightAttributes[3];
                    Airport flightDepartureAirport = null;
                    String flightArrivalAirportId = flightAttributes[4];
                    Airport flightArrivalAirport = null;

                    String flightInstancesIds = flightAttributes[5];

                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(flightDepartureAirportId)){
                            flightDepartureAirport = airport;
                            break;
                        }
                    }

                    for(Airport airport : airports){
                        if(airport.getId().toString().equals(flightArrivalAirportId)){
                            flightArrivalAirport = airport;
                            break;
                        }
                    }
                    CargoFlight newFlight = addNewCargoFlight(flightNumber, flightDepartureAirport, flightArrivalAirport);
                    if (!flightInstancesIds.isEmpty()) {
                        try (Scanner flightInstancesScanner = new Scanner(flightsInstancesFile)) {
                            while (flightInstancesScanner.hasNextLine()) {
                                String flightInstance = flightInstancesScanner.nextLine();
                                String[] flightInstanceAttributes = flightInstance.split(",", -1);
                                if(flightInstanceAttributes[0].equals(FlightInstanceType.CARGO.toString())) {
                                    String flightInstanceId = flightInstanceAttributes[1];
                                    String flightInstanceAircraftId = flightInstanceAttributes[2];
                                    CargoAircraft flightInstanceAircraft = null;
                                    Double flightInstanceDistance;
                                    try {
                                        flightInstanceDistance = Double.valueOf(flightInstanceAttributes[3]);
                                    } catch (NumberFormatException e) {
                                        continue;
                                    }
                                    LocalDateTime flightInstanceDepartureDateTime;
                                    LocalDateTime flightInstanceArrivalDateTime;
                                    try {
                                        flightInstanceDepartureDateTime = LocalDateTime.parse(flightInstanceAttributes[4]);
                                        flightInstanceArrivalDateTime = LocalDateTime.parse(flightInstanceAttributes[5]);
                                    } catch (DateTimeParseException e) {
                                        continue;
                                    }
                                    try {
                                        for (Aircraft aircraft : aircrafts) {
                                            if (aircraft.getId().toString().equals(flightInstanceAircraftId)) {
                                                flightInstanceAircraft = (CargoAircraft) aircraft;
                                                break;
                                            }
                                        }
                                    } catch (ClassCastException e) {
                                        continue;
                                    }
                                    String[] flightInstanceIdsArray = flightInstancesIds.split(";");
                                    for (String flightInstanceIdNumber : flightInstanceIdsArray) {
                                        if (flightInstanceId.equals(flightInstanceIdNumber)) {
                                            CargoFlightInstance newFlightInstance = newFlight.addCargoFlightInstance(flightInstanceAircraft, flightInstanceDistance, flightInstanceDepartureDateTime, flightInstanceArrivalDateTime);
                                        }
                                    }
                                } else {
                                    continue;
                                }


                            }
                        } catch (IOException e) {
                            JOptionPane.showMessageDialog(contentPanel, "Error loading FlightInstances data from file.");
                        }
                    }
                } else {
                    continue;
                }

            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading flights or FlightInstances data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadPassengersAndBookings(){
        try(Scanner passengersScanner = new Scanner(passengersFile)){
            while(passengersScanner.hasNextLine()){
                String passenger = passengersScanner.nextLine();
                String[] passengerAttributes = passenger.split(",", -1);

                String passengerFirstName = passengerAttributes[1];
                String passengerLastName = passengerAttributes[2];
                LocalDate passengerBirthDate;
                try {
                    passengerBirthDate = LocalDate.parse(passengerAttributes[3]);
                } catch (DateTimeParseException e){
                    continue;
                }
                String passengerPhoneNumber = passengerAttributes[4];
                String passengerEmail = passengerAttributes[5];
                String passengerPassportNumber = passengerAttributes[6];
                String passengerPassportCountryId = passengerAttributes[7];
                Country passengerPassportCountry = null;

                for(Country country : countries){
                    if(country.getId().toString().equals(passengerPassportCountryId)){
                        passengerPassportCountry = country;
                        break;
                    }
                }

                String passengerBookingsIds = passengerAttributes[8];


                Passenger newPassenger = addNewPassenger(passengerFirstName, passengerLastName, passengerPhoneNumber, passengerEmail, passengerPassportNumber, passengerPassportCountry, passengerBirthDate);
                if (!passengerBookingsIds.isEmpty()) {
                    try (Scanner bookingsScanner = new Scanner(bookingsFile)) {
                        while (bookingsScanner.hasNextLine()) {
                            String booking = bookingsScanner.nextLine();
                            String[] bookingAttributes = booking.split(",");
                            String  bookingId = bookingAttributes[0];
                            String bookingReference =  bookingAttributes[1];
                            String bookingFlightInstanceId =  bookingAttributes[2];
                            CommercialFlightInstance bookingFlightInstance = null;
                            String bookingFareId = bookingAttributes[3];
                            Fare bookingFare = null;
                            String bookingSeatId = bookingAttributes[4];
                            Seat bookingSeat = null;

                            for(CommercialFlight flight : getCommercialFlights()){
                                for(CommercialFlightInstance flightInstance : flight.getFlightInstances()){
                                    if(flightInstance.getId().toString().equals(bookingFlightInstanceId)){
                                        bookingFlightInstance = flightInstance;
                                        break;
                                    }
                                }

                            }
                            try {
                                for(Fare fare : bookingFlightInstance.getFares()){
                                    if(fare.getId().toString().equals(bookingFareId)){
                                        bookingFare = fare;
                                        break;
                                    }
                                }

                                for (Seat seat : bookingFare.getCabin().getSeats()) {
                                    if (seat.getId().toString().equals(bookingSeatId)) {
                                        bookingSeat = seat;
                                        break;
                                    }
                                }
                            } catch (NullPointerException e){
                                continue;
                            }

                            Double bookingPrice;
                            try{
                                bookingPrice = Double.valueOf(bookingAttributes[5]);
                            } catch (NumberFormatException e){
                                continue;
                            }


                            String[] bookingIdsArray = passengerBookingsIds.split(";");
                            for (String bookingIdNumber : bookingIdsArray) {
                                if (bookingId.equals(bookingIdNumber)) {
                                    newPassenger.addBooking(bookingReference, bookingFlightInstance, bookingFare, bookingSeat, bookingPrice);
                                }
                            }
                        }
                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(contentPanel, "Error loading bookings data from file.");
                    }
                }
            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading passengers or bookings data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadPilots(){
        try(Scanner pilotsScanner = new Scanner(pilotsFile)){
            while(pilotsScanner.hasNextLine()){
                String pilot = pilotsScanner.nextLine();
                String[] pilotAttributes = pilot.split(",");
                String pilotFirstName = pilotAttributes[1];
                String pilotLastName = pilotAttributes[2];
                String pilotPhoneNumber = pilotAttributes[3];
                String pilotEmail = pilotAttributes[4];
                String pilotPassportNumber = pilotAttributes[5];
                String pilotPassportCountryId = pilotAttributes[6];
                Country pilotPassportCountry = null;

                for(Country country : countries){
                    if(country.getId().toString().equals(pilotPassportCountryId)){
                        pilotPassportCountry = country;
                        break;
                    }
                }

                LocalDate pilotBirthDate = LocalDate.parse(pilotAttributes[7]);

                Integer pilotSalary;

                String pilotLicenceNumber = pilotAttributes[9];


                Integer pilotFlightHours;

                try{
                    pilotSalary = Integer.valueOf(pilotAttributes[8]);
                    pilotFlightHours = Integer.valueOf(pilotAttributes[10]);
                } catch (NumberFormatException e){
                    continue;
                }
                addNewPilot(pilotLicenceNumber, pilotFlightHours, pilotFirstName, pilotLastName, pilotPhoneNumber, pilotEmail, pilotPassportNumber, pilotPassportCountry, pilotBirthDate, pilotSalary);
            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading Pilots data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }
    private void loadFlightAttendants(){
        try(Scanner flightAttendantsScanner = new Scanner(flightAttendantsFile)){
            while(flightAttendantsScanner.hasNextLine()){
                String flightAttendant = flightAttendantsScanner.nextLine();
                String[] flightAttendantAttributes = flightAttendant.split(",");
                String flightAttendantFirstName = flightAttendantAttributes[1];
                String flightAttendantLastName = flightAttendantAttributes[2];
                String flightAttendantPhoneNumber = flightAttendantAttributes[3];
                String flightAttendantEmail = flightAttendantAttributes[4];
                String flightAttendantPassportNumber = flightAttendantAttributes[5];
                String flightAttendantPassportCountryId = flightAttendantAttributes[6];
                Country flightAttendantPassportCountry = null;

                for(Country country : countries){
                    if(country.getId().toString().equals(flightAttendantPassportCountryId)){
                        flightAttendantPassportCountry = country;
                        break;
                    }
                }

                LocalDate flightAttendantBirthDate = LocalDate.parse(flightAttendantAttributes[7]);

                Integer flightAttendantSalary;

                Integer flightAttendantYearsOfExperience;

                Boolean flightAttendantIsCertifiedInFirstAid = Boolean.valueOf(flightAttendantAttributes[10]);
                try{
                    flightAttendantSalary = Integer.valueOf(flightAttendantAttributes[8]);
                    flightAttendantYearsOfExperience = Integer.valueOf(flightAttendantAttributes[9]);
                } catch (NumberFormatException e){
                    continue;
                }
                addNewFlightAttendant(flightAttendantYearsOfExperience, flightAttendantIsCertifiedInFirstAid, flightAttendantFirstName, flightAttendantLastName, flightAttendantPhoneNumber, flightAttendantEmail, flightAttendantPassportNumber, flightAttendantPassportCountry, flightAttendantBirthDate, flightAttendantSalary);
            }
        } catch (IOException e){
            JOptionPane.showMessageDialog(contentPanel, "Error loading FlightAttendantss data from file.");
        } catch (ArrayIndexOutOfBoundsException e){
            // Data file is empty, no need to load data.
        }
    }

    /**
     * These are methods that renders their relevant panel to the {@link #contentPanel} (Pushing the previous panel into the {@link #previousForms} stack):
     * <ul>
     *     <li>{@link #setPreviousPanel} (Uses the {@link #previousForms} stack to find, render the previous panel, and pop the previous panel from the stack.)</li>
     *     <li>{@link #setContentPanel}</li>
     *     <li>{@link #setMainMenuPanel}</li>
     *     <li>{@link #setLanguagesPanel}</li>
     *     <li>{@link #setCountriesPanel}</li>
     *     <li>{@link #setAirportsPanel}</li>
     *     <li>{@link #setAircraftsPanel}</li>
     *     <li>{@link #setManufacturersPanel}</li>
     *     <li>{@link #setCommercialAircraftsPanel}</li>
     *     <li>{@link #setCargoAircraftsPanel}</li>
     *     <li>{@link #setFlightAttendantsPanel}</li>
     *     <li>{@link #setPilotsPanel}</li>
     *     <li>{@link #setEmployeesPanel}</li>
     *     <li>{@link #setFlightsPanel}</li>
     *     <li>{@link #setCommercialFlightsPanel}</li>
     *     <li>{@link #setCargoFlightsPanel}</li>
     *     <li>{@link #setPassengersPanel}</li>
     * </ul>
     */
    public void setPreviousPanel() {
        Object previousForm = previousForms.pop();
        if (previousForm instanceof Languages) {
            currentForm = languagesForm;
            languagesForm.populateData();
            setContentPanel(languagesForm.getLanguagesPanel());
        } else if (previousForm instanceof Countries) {
            currentForm = countriesForm;
            countriesForm.populateData();
            setContentPanel(countriesForm.getCountriesPanel());
        } else if (previousForm instanceof Airports) {
            currentForm = airportsForm;
            airportsForm.populateData();
            setContentPanel(airportsForm.getAirportsPanel());
        } else if (previousForm instanceof MainMenu) {
            currentForm = mainMenuForm;
            setContentPanel(mainMenuForm.getPanel());
        } else if (previousForm instanceof Aircrafts) {
            currentForm = aircraftsForm;
            setContentPanel(aircraftsForm.getPanel());
        } else if (previousForm instanceof Manufacturers) {
            currentForm = manufacturersForm;
            manufacturersForm.populateData();
            setContentPanel(manufacturersForm.getManufacturersPanel());
        } else if (previousForm instanceof CommercialAircrafts) {
            currentForm = commercialAircraftsForm;
            commercialAircraftsForm.populateData();
            setContentPanel(commercialAircraftsForm.getAircraftsPanel());
        } else if (previousForm instanceof CargoAircrafts) {
            currentForm = cargoAircraftsForm;
            cargoAircraftsForm.populateData();
            setContentPanel(cargoAircraftsForm.getAircraftsPanel());
        } else if (previousForm instanceof Pilots) {
            currentForm = pilotsForm;
            pilotsForm.populateData();
            setContentPanel(pilotsForm.getPanel());
        } else if (previousForm instanceof FlightAttendants) {
            currentForm = flightAttendatnsForm;
            flightAttendatnsForm.populateData();
            setContentPanel(flightAttendatnsForm.getPanel());
        } else if (previousForm instanceof Employees) {
            currentForm = employeesForm;
            setContentPanel(employeesForm.getPanel());
        } else if (previousForm instanceof Flights) {
            currentForm = flightsForm;
            setContentPanel(flightsForm.getPanel());
        } else if (previousForm instanceof CommercialFlights) {
            currentForm = commercialFlightsForm;
            commercialFlightsForm.populateData();
            setContentPanel(commercialFlightsForm.getFlightsPanel());
        } else if (previousForm instanceof CargoFlights) {
            currentForm = cargoFlightsForm;
            cargoFlightsForm.populateData();
            setContentPanel(cargoFlightsForm.getFlightsPanel());
        } else if (previousForm instanceof Passengers) {
            currentForm = passengersForm;
            passengersForm.populateData();
            setContentPanel(passengersForm.getPassengersPanel());
        } else {
            JOptionPane.showMessageDialog(contentPanel, "Error: No previous aircraftsPanel found. Try again.");
        }


    }

    public void setContentPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    public void setMainMenuPanel() {
        previousForms.clear();
        currentForm = mainMenuForm;
        setContentPanel(mainMenuForm.getPanel());
    }
    public void setLanguagesPanel() {
        previousForms.push(currentForm);
        currentForm = languagesForm;
        languagesForm.populateData();
        setContentPanel(languagesForm.getLanguagesPanel());
    }
    public void setCountriesPanel() {
        previousForms.push(currentForm);
        currentForm = countriesForm;
        countriesForm.populateData();
        setContentPanel(countriesForm.getCountriesPanel());
    }
    public void setAirportsPanel() {
        previousForms.push(currentForm);
        currentForm = airportsForm;
        airportsForm.populateData();
        setContentPanel(airportsForm.getAirportsPanel());
    }
    public void setAircraftsPanel() {
        previousForms.push(currentForm);
        currentForm = aircraftsForm;
        setContentPanel(aircraftsForm.getPanel());
    }
    public void setManufacturersPanel() {
        previousForms.push(currentForm);
        currentForm = manufacturersForm;
        manufacturersForm.populateData();
        setContentPanel(manufacturersForm.getManufacturersPanel());
    }
    public void setCommercialAircraftsPanel() {
        previousForms.push(currentForm);
        currentForm = commercialAircraftsForm;
        commercialAircraftsForm.populateData();
        setContentPanel(commercialAircraftsForm.getAircraftsPanel());
    }
    public void setCargoAircraftsPanel() {
        previousForms.push(currentForm);
        currentForm = cargoAircraftsForm;
        cargoAircraftsForm.populateData();
        setContentPanel(cargoAircraftsForm.getAircraftsPanel());
    }
    public void setFlightAttendantsPanel() {
        previousForms.push(currentForm);
        currentForm = flightAttendatnsForm;
        flightAttendatnsForm.populateData();
        setContentPanel(flightAttendatnsForm.getPanel());
    }
    public void setPilotsPanel() {
        previousForms.push(currentForm);
        currentForm = pilotsForm;
        pilotsForm.populateData();
        setContentPanel(pilotsForm.getPanel());
    }
    public void setEmployeesPanel() {
        previousForms.push(currentForm);
        currentForm = employeesForm;
        setContentPanel(employeesForm.getPanel());
    }
    public void setFlightsPanel() {
        previousForms.push(currentForm);
        currentForm = flightsForm;
        setContentPanel(flightsForm.getPanel());
    }
    public void setCommercialFlightsPanel() {
        previousForms.push(currentForm);
        currentForm = commercialFlightsForm;
        commercialFlightsForm.populateData();
        setContentPanel(commercialFlightsForm.getFlightsPanel());
    }
    public void setCargoFlightsPanel() {
        previousForms.push(currentForm);
        currentForm = cargoFlightsForm;
        cargoFlightsForm.populateData();
        setContentPanel(cargoFlightsForm.getFlightsPanel());
    }
    public void setPassengersPanel() {
        previousForms.push(currentForm);
        currentForm = passengersForm;
        passengersForm.populateData();
        setContentPanel(passengersForm.getPassengersPanel());
    }

    /**
     * These methods create new objects and adds them to the relevant array list and hash map then returns the added object:
     * <ul>
     *     <li>{@link #addNewLanguage}</li>
     *     <li>{@link #addNewCountry}</li>
     *     <li>{@link #addNewAirport}</li>
     *     <li>{@link #addNewManufacturer}</li>
     *     <li>{@link #addNewCommercialAircraft}</li>
     *     <li>{@link #addNewCargoAircraft}</li>
     *     <li>{@link #addNewCommercialFlight}</li>
     *     <li>{@link #addNewCommercialFlight}</li>
     *     <li>{@link #addNewCargoFlight}</li>
     *     <li>{@link #addNewPassenger}</li>
     *     <li>{@link #addNewPilot}</li>
     *     <li>{@link #addNewFlightAttendant}</li>
     * </ul>
     */
    public Language addNewLanguage(String name) {
        Language language = searchLanguage("name", name);
        if (language == null) {
            Language newLanguage = new Language(name);
            languages.add(newLanguage);
            languagesMap.put("id:"+newLanguage.getId(), newLanguage);
            languagesMap.put("name:"+newLanguage.getName().toLowerCase(), newLanguage);
            return newLanguage;
        } else {
            return null;
        }
    }
    public Country addNewCountry(String name, String nationality, Language language) {
        Country countrySearchName = searchCountry("name", name);
        Country countrySearchNationality = searchCountry("nationality", nationality);
        if (countrySearchName == null && countrySearchNationality == null) {
            Country newCountry = new Country(name, nationality, language);
            countries.add(newCountry);
            countriesMap.put("id:"+newCountry.getId(), newCountry);
            countriesMap.put("name:"+newCountry.getName().toLowerCase(), newCountry);
            countriesMap.put("nationality:"+newCountry.getNationality().toLowerCase(), newCountry);
            return newCountry;
        } else {
            return null;
        }
    }
    public Airport addNewAirport(String name, String code, City city) {
        Airport airportSearchCode = searchAirport("code", code);
        Airport airportSearchName = searchAirport("name", name);
        if (airportSearchCode == null && airportSearchName == null) {
            Airport newAirport = new Airport(code, name, city);
            airports.add(newAirport);
            airportsMap.put("id:"+newAirport.getId(), newAirport);
            airportsMap.put("code:"+newAirport.getCode().toLowerCase(), newAirport);
            airportsMap.put("name:"+newAirport.getName().toLowerCase(), newAirport);
            return newAirport;
        } else {
            return null;
        }
    }
    public Manufacturer addNewManufacturer(String name) {
        Manufacturer manufacturerSearchName = searchManufacturer("name", name);
        if (manufacturerSearchName == null) {
            Manufacturer newManufacturer = new Manufacturer(name);
            manufacturers.add(newManufacturer);
            manufacturersMap.put("id:"+newManufacturer.getId(), newManufacturer);
            manufacturersMap.put("name:"+newManufacturer.getName().toLowerCase(), newManufacturer);
            return newManufacturer;
        } else {
            return null;
        }
    }
    public CommercialAircraft addNewCommercialAircraft(Model model, Airport currentAirport, Integer crewCapacity, Integer maxOverheadBaggageWeightKg, Integer maxCheckedBaggageweightKg) {
        CommercialAircraft newCommercialAircraft = new CommercialAircraft(model, currentAirport, crewCapacity, maxOverheadBaggageWeightKg, maxCheckedBaggageweightKg);
        aircrafts.add(newCommercialAircraft);
        aircraftsMap.put("id:"+newCommercialAircraft.getId(), newCommercialAircraft);
        return newCommercialAircraft;
    }
    public CargoAircraft addNewCargoAircraft(Model model, Airport currentAirport, Double maxCargoWeightKg) {
        CargoAircraft newCargoAircraft = new CargoAircraft(model, currentAirport, maxCargoWeightKg);
        aircrafts.add(newCargoAircraft);
        aircraftsMap.put("id:"+newCargoAircraft.getId(), newCargoAircraft);
        return newCargoAircraft;
    }
    public CommercialFlight addNewCommercialFlight(String number, Airport departureAirport, Airport arrivalAirport) {
        CommercialFlight commercialFlightSearchName = (CommercialFlight) searchFlight("number", number);
        if (commercialFlightSearchName == null) {
            CommercialFlight newCommercialFlight = new CommercialFlight(number, departureAirport, arrivalAirport);
            flights.add(newCommercialFlight);
            flightsMap.put("id:"+newCommercialFlight.getId(), newCommercialFlight);
            flightsMap.put("number:"+newCommercialFlight.getNumber().toLowerCase(), newCommercialFlight);
            return newCommercialFlight;
        } else {
            return null;
        }
    }
    public CargoFlight addNewCargoFlight(String number, Airport departureAirport, Airport arrivalAirport){
        CargoFlight cargoFlightSearchName = (CargoFlight) searchFlight("number", number);
        if (cargoFlightSearchName == null) {
            CargoFlight newCargoFlight = new CargoFlight(number, departureAirport, arrivalAirport);
            flights.add(newCargoFlight);
            flightsMap.put("id:"+newCargoFlight.getId(), newCargoFlight);
            flightsMap.put("number:"+newCargoFlight.getNumber().toLowerCase(), newCargoFlight);
            return newCargoFlight;
        } else {
            return null;
        }
    }
    public Passenger addNewPassenger(String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate){
            Passenger newPassenger = new Passenger(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate);
            passengers.add(newPassenger);
            passengersMap.put("id:"+newPassenger.getId(), newPassenger);
            return newPassenger;
    }
    public Pilot addNewPilot(String licenseNumber, Integer flightHours, String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate, Integer salary){
        Pilot newPilot = new Pilot(licenseNumber, flightHours, firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
        pilots.add(newPilot);
        pilotsMap.put("id:"+newPilot.getId(), newPilot);
        return newPilot;
    }
    public FlightAttendant addNewFlightAttendant(Integer yearsOfExperience, Boolean isCertifiedInFirstAid, String firstName, String lastName, String phoneNumber, String email, String passportNumber, Country passportCountry, LocalDate birthDate, Integer salary){
        FlightAttendant newFlightAttendant = new FlightAttendant(yearsOfExperience, isCertifiedInFirstAid, firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
        flightAttendants.add(newFlightAttendant);
        flightAttendantsMap.put("id:"+newFlightAttendant.getId(), newFlightAttendant);
        return newFlightAttendant;
    }

    /**
     * These methods delete objects by removing them from the relevant array list and hash map then returns the removed object:
     * <ul>
     *     <li>{@link #removeLanguage}</li>
     *     <li>{@link #removeCountry}</li>
     *     <li>{@link #removeAirport}</li>
     *     <li>{@link #removeManufacturer}</li>
     *     <li>{@link #removeCommercialAircraft}</li>
     *     <li>{@link #removeCargoAircraft}</li>
     *     <li>{@link #removeCommercialFlight}</li>
     *     <li>{@link #removeCargoFlight}</li>
     *     <li>{@link #removePassenger}</li>
     *     <li>{@link #removePilot}</li>
     *     <li>{@link #removeFlightAttendant}</li>
     * </ul>
     */
    public Language removeLanguage(Language language){
        languages.remove(language);
        languagesMap.remove("id:"+language.getId());
        languagesMap.remove("name:"+language.getName());
        return language;
    }
    public Country removeCountry(Country country){
        countries.remove(country);
        countriesMap.remove("id:"+country.getId());
        countriesMap.remove("name:"+country.getName().toLowerCase());
        countriesMap.remove("nationality:"+country.getNationality().toLowerCase());
        return country;
    }
    public Airport removeAirport(Airport airport){
        airports.remove(airport);
        airportsMap.remove("id:"+airport.getId());
        airportsMap.remove("code:"+airport.getCode().toLowerCase());
        airportsMap.remove("name:"+airport.getName().toLowerCase());
        return airport;
    }
    public Manufacturer removeManufacturer(Manufacturer manufacturer){
        manufacturers.remove(manufacturer);
        manufacturersMap.remove("id:"+manufacturer.getId());
        manufacturersMap.remove("name:"+manufacturer.getName().toLowerCase());
        return manufacturer;
    }
    public CommercialAircraft removeCommercialAircraft(CommercialAircraft commercialAircraft){
        aircrafts.remove(commercialAircraft);
        aircraftsMap.remove("id:"+commercialAircraft.getId());
        return commercialAircraft;
    }
    public CargoAircraft removeCargoAircraft(CargoAircraft cargoAircraft){
        aircrafts.remove(cargoAircraft);
        aircraftsMap.remove("id:"+cargoAircraft.getId());
        return cargoAircraft;
    }
    public CommercialFlight removeCommercialFlight(CommercialFlight commercialFlight){
        flights.remove(commercialFlight);
        flightsMap.remove("id:"+commercialFlight.getId());
        flightsMap.remove("number:"+commercialFlight.getNumber().toLowerCase());
        return commercialFlight;
    }
    public CargoFlight removeCargoFlight(CargoFlight cargoFlight){
        flights.remove(cargoFlight);
        flightsMap.remove("id:"+cargoFlight.getId());
        flightsMap.remove("number:"+cargoFlight.getNumber().toLowerCase());
        return cargoFlight;
    }
    public Passenger removePassenger(Passenger passenger){
        passengers.remove(passenger);
        passengersMap.remove("id:"+passenger.getId());
        return passenger;
    }
    public Pilot removePilot(Pilot pilot){
        pilots.remove(pilot);
        pilotsMap.remove("id:"+pilot.getId());
        return pilot;
    }
    public FlightAttendant removeFlightAttendant(FlightAttendant flightAttendant){
        flightAttendants.remove(flightAttendant);
        pilotsMap.remove("id:"+flightAttendant.getId());
        return flightAttendant;
    }

    /**
     * A getter for the lock object.
     * @return {@link #lock}
     */
    public Object getLock() {
        return lock;
    }

    /**
     * Getters for the objects array lists:
     * <li>{@link #getPilots}</li>
     * <li>{@link #getFlightAttendants}</li>
     * <li>{@link #getPassengers}</li>
     * <li>{@link #getCargoAircrafts}</li>
     * <li>{@link #getCommercialAircrafts}</li>
     * <li>{@link #getCargoFlights}</li>
     * <li>{@link #getCommercialFlights}</li>
     * <li>{@link #getManufacturers}</li>
     * <li>{@link #getAirports}</li>
     * <li>{@link #getCountries}</li>
     * <li>{@link #getLanguages}</li>
     */
    public List<Pilot> getPilots() {
        return pilots;
    }
    public List<FlightAttendant> getFlightAttendants() {
        return flightAttendants;
    }
    public List<Passenger> getPassengers() {
        return passengers;
    }
    public List<CargoAircraft> getCargoAircrafts() {

        List<CargoAircraft> cargoAircrafts = new ArrayList<>();
        for(Aircraft aircraft : aircrafts){
            if(aircraft.aircraftType.equals(AircraftType.CARGO)){
                cargoAircrafts.add((CargoAircraft) aircraft);
            }
        }
        return cargoAircrafts;
    }
    public List<CommercialAircraft> getCommercialAircrafts() {
        List<CommercialAircraft> commercialAircrafts = new ArrayList<>();
        for(Aircraft aircraft : aircrafts){
            if(aircraft.aircraftType.equals(AircraftType.COMMERCIAL)){
                commercialAircrafts.add((CommercialAircraft) aircraft);
            }
        }
        return commercialAircrafts;
    }
    public List<CargoFlight> getCargoFlights() {

        List<CargoFlight> cargoFlights = new ArrayList<>();
        for(Flight flight : flights){
            if(flight.flightType.equals(FlightType.CARGO)){
                cargoFlights.add((CargoFlight) flight);
            }
        }
        return cargoFlights;
    }
    public List<CommercialFlight> getCommercialFlights() {
        List<CommercialFlight> commercialFlights = new ArrayList<>();
        for(Flight flight : flights){
            if(flight.flightType.equals(FlightType.COMMERCIAL)){
                commercialFlights.add((CommercialFlight) flight);
            }
        }
        return commercialFlights;
    }
    public List<Manufacturer> getManufacturers() {
        return manufacturers;
    }
    public List<Airport> getAirports() {
        return airports;
    }
    public List<Country> getCountries() {
        return countries;
    }
    public List<Language> getLanguages() {
        return this.languages;
    }

    /**
     * These methods use method overloading and hash maps to search for and return an object:
     * <ul>
     *     <li>{@link #searchLanguage}</li>
     *     <li>{@link #searchCountry}</li>
     *     <li>{@link #searchAirport}</li>
     *     <li>{@link #searchManufacturer}</li>
     *     <li>{@link #searchAircraft}</li>
     *     <li>{@link #searchFlight}</li>
     *     <li>{@link #searchPassenger}</li>
     *     <li>{@link #searchPilot}</li>
     *     <li>{@link #searchFlightAttendant}</li>
     * </ul>
     */
    public Language searchLanguage(String attributeName, Integer attributeValue) {
        return languagesMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Language searchLanguage(String attributeName, String attributeValue){
        return languagesMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }
    public Country searchCountry(String attributeName, Integer attributeValue) {
        return countriesMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Country searchCountry(String attributeName, String attributeValue){
        return countriesMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }
    public Airport searchAirport(String attributeName, Integer attributeValue) {
        return airportsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Airport searchAirport(String attributeName, String attributeValue) {
        return airportsMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }
    public Manufacturer searchManufacturer(String attributeName, Integer attributeValue) {
        return manufacturersMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Manufacturer searchManufacturer(String attributeName, String attributeValue){
        return manufacturersMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }
    public Aircraft searchAircraft(String attributeName, Integer attributeValue) {
        return aircraftsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Flight searchFlight(String attributeName, Integer attributeValue) {
        return flightsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Flight searchFlight(String attributeName, String attributeValue) {
        return flightsMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }
    public Passenger searchPassenger(String attributeName, Integer attributeValue) {
        return passengersMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Pilot searchPilot(String attributeName, Integer attributeValue) {
        return pilotsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public FlightAttendant searchFlightAttendant(String attributeName, Integer attributeValue) {
        return flightAttendantsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }

}
