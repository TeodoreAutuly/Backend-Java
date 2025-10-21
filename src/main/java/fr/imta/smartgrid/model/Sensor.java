package fr.imta.smartgrid.model;

import java.util.ArrayList;
import java.util.List;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "sensor")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;

    private String description;

    @ManyToOne
    @JoinColumn(name = "grid")
    private Grid grid;

    @ManyToMany(mappedBy = "sensors")
    private List<Person> owners = new ArrayList<>();

    @OneToMany(mappedBy = "sensor")
    private List<Measurement> measurements = new ArrayList<>();

    public JsonObject toJSON() {
         // Start building the JSON response
        JsonObject response = new JsonObject();
        response.put("id", this.getId());
        response.put("name", this.getName());
        response.put("description", this.getDescription());
        response.put("kind", this.getClass().getSimpleName());
        
        // Add grid ID if available
        if (this.getGrid() != null) {
            response.put("grid", this.getGrid().getId());
        } else {
            response.put("grid", (Integer) null);
        }
        
        // Add available measurements
        JsonArray measurements = new JsonArray();
        if (this.getMeasurements() != null) {
            for (var measurement : this.getMeasurements()) {
                measurements.add(measurement.getId());
            }
        }
        response.put("available_measurements", measurements);
        
        // Add owners
        JsonArray owners = new JsonArray();
        if (this.getOwners() != null) {
            for (var owner : this.getOwners()) {
                owners.add(owner.getId());
            }
        }
        response.put("owners", owners);
        
        // Add type-specific fields based on sensor type
        if (this instanceof EVCharger) {
            response.put("max_power", ((EVCharger)this).getMaxPower());
            response.put("type", ((EVCharger)this).getType());
            response.put("maxAmp", ((EVCharger)this).getMaxAmp());
            response.put("voltage", ((EVCharger)this).getVoltage());
        }
        // Add handling for other sensor types
        if (this instanceof WindTurbine) {
            response.put("power_source", ((Producer)this).getPowerSource());
            response.put("height", ((WindTurbine)this).getHeight());
            response.put("blade_length", ((WindTurbine)this).getBladeLength());
        }
        // Add handling for other sensor types
        if (this instanceof SolarPanel) {
            response.put("efficiency", ((SolarPanel)this).getEfficiency());
        }

        return response;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Grid getGrid() {
        return grid;
    }

    public void setGrid(Grid grid) {
        this.grid = grid;
    }

    public List<Person> getOwners() {
        return owners;
    }

    public void setOwners(List<Person> owners) {
        this.owners = owners;
    }

    public List<Measurement> getMeasurements() {
        return measurements;
    }

    public void setMeasurements(List<Measurement> measurements) {
        this.measurements = measurements;
    }

    
}
