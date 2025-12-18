import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents an aircraft manufacturer.
 */
public class Manufacturer {
    /// Using AtomicInteger (a thread safe library) to generate a unique ids for objects.
    private static final AtomicInteger uniqueId = new AtomicInteger(0);
    private final Integer id = uniqueId.getAndIncrement();
    private String name;
    /// array list of models that are a composition of this class objects.
    private final List<Model> models = new ArrayList<>();
    /// storing unique attribute values as keys to the object to faster access when querying.
    private final HashMap<String, Model> modelsMap = new HashMap<>();

    public Manufacturer(String name) {
        this.name = name;
    }

    /**
     * Create new Model and adds it to the {@link #models} and {@link #modelsMap} then returns the added Model:
     */
    public Model addModel(String name) {
        Model model = searchModel("name", name);
        if (model == null) {
            Model newModel = new Model(name, this);
            models.add(newModel);
            modelsMap.put("id:"+newModel.getId(), newModel);
            modelsMap.put("name:"+newModel.getName().toLowerCase(), newModel);
            return newModel;
        } else {
            return null;
        }
    }

    /**
     * Delete a Model from the manufacturer by removing it from {@link #models} and {@link #modelsMap} then returns the removed Model:
     */
    public Model removeModel(Model model) {
        this.models.remove(model);
        modelsMap.remove("id:"+model.getId());
        modelsMap.remove("name:"+model.getName().toLowerCase());
        return model;
    }

    /**
     * Use method overloading and hash maps to search for and return a Model object:
     */
    public Model searchModel(String attributeName, Integer attributeValue) {
        return modelsMap.get(attributeName.toLowerCase()+":"+attributeValue);
    }
    public Model searchModel(String attributeName, String attributeValue){
        return modelsMap.get(attributeName.toLowerCase()+":"+attributeValue.toLowerCase());
    }

    ///getters, setters and toString
    public String getName() {
        return name;
    }
    public List<Model> getModels() {
        return models;
    }
    public Integer getId() {
        return id;
    }
    public void setName(String name) {
        this.name = name;
    }


    @Override
    public String toString() {
        return name;
    }


}
