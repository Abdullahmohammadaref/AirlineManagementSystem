import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents an aircraft country.
 */
public class Country {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    private String nationality;
    private Language language;
    /// array list of cities that are a composition of this class objects.
    private final List<City> cities = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, City> citiesMap = new HashMap<>();

    public Country(String name, String nationality, Language language) {
        this.language = language;
        this.name = name;
        this.nationality = nationality;
    }

    /**
     * Create new City and adds it to the {@link #cities} and {@link #citiesMap} then returns the added City:
     */
    public City addCity(String name) {

        City city = searchCity("name", name);
        if (city == null) {
            City newCity = new City(name, this);
            cities.add(newCity);
            citiesMap.put("id:"+newCity.getId(), newCity);
            citiesMap.put("name:"+newCity.getName().toLowerCase(), newCity);
            return newCity;
        } else {
            return null;
        }
    }

    /**
     * Delete a City from the country by removing it from {@link #cities} and {@link #citiesMap} then returns the removed City:
     */
    public City removeCity(City city) {
        cities.remove(city);
        citiesMap.remove("id:"+city.getId());
        citiesMap.remove("name:"+city.getName().toLowerCase());
        return city;
    }

    /**
     * Use method overloading and hash maps to search for and return a City object:
     */
    public City searchCity(String attributeName, Integer attributeValue) {
        return citiesMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public City searchCity(String attributeName, String attributeValue){
        return citiesMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }

    ///getters, setters and toString
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNationality() {
        return nationality;
    }

    public Language getLanguage() {
        return language;
    }

    public List<City> getCities() {
        return cities;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    @Override
    public String toString() {
        return name;
    }
}