package fr.imta.smartgrid.server.PostHandlers;

import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.SolarPanel;
import fr.imta.smartgrid.model.WindTurbine;
import fr.imta.smartgrid.model.Person;
import fr.imta.smartgrid.model.Producer;
import fr.imta.smartgrid.model.Consumer;
import fr.imta.smartgrid.model.EVCharger;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import io.vertx.core.json.JsonArray;



import jakarta.persistence.EntityManager;

public class PostSensorHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PostSensorHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Get the JSON body
            JsonObject json = event.body().asJsonObject();
            
            // Get the sensor ID from the request path parameter
            String idParam = event.pathParam("id");
            if (idParam == null) {
                event.response().setStatusCode(400).end("Missing sensor id");
                return;
            }
            
            Integer sensorId = Integer.parseInt(idParam);
            
            // Begin transaction
            db.getTransaction().begin();
            
            // Find the sensor
            Sensor sensor = db.find(Sensor.class, sensorId);
            if (sensor == null) {
                db.getTransaction().rollback();
                event.response().setStatusCode(404).end("Sensor not found with id: " + sensorId);
                return;
            }
            
            // Update common sensor properties
            if (json.containsKey("name")) {
                sensor.setName(json.getString("name"));
            }
            if (json.containsKey("description")) {
                sensor.setDescription(json.getString("description"));
            }

            // Update owners if provided
            if (json.containsKey("owners")) {
                JsonArray ownersArray = json.getJsonArray("owners");
                
                // Clear existing owners
                sensor.getOwners().clear();
                
                // Add new owners
                for (int i = 0; i < ownersArray.size(); i++) {
                    Integer personId = ownersArray.getInteger(i);
                    Person person = db.find(Person.class, personId);
                    if (person != null) {
                        sensor.getOwners().add(person);
                    }
                }
            }

            // Update type-specific properties
            // Producer field
            if (json.containsKey("power_source")) {
                Producer prodSensor = (Producer) sensor;
                prodSensor.setPowerSource(json.getString("power_source"));
            }

            // Consumer field
            if (json.containsKey("max_power")) {
                Consumer conSensor = (Consumer) sensor;
                conSensor.setMaxPower(json.getDouble("max_power"));
            }

            // Solar panel field
            if (json.containsKey("efficiency")) {
                SolarPanel solSensor = (SolarPanel) sensor;
                solSensor.setEfficiency(json.getFloat("efficiency"));
            }

            // Wind turbine fields
            if (json.containsKey("height")) {
                WindTurbine windSensor = (WindTurbine) sensor;
                windSensor.setHeight(json.getDouble("height"));
            }
            if (json.containsKey("blade_length")) {
                WindTurbine windSensor = (WindTurbine) sensor;
                windSensor.setHeight(json.getDouble("blade_length"));
            }

            // EV charger fields
            if (json.containsKey("type")) {
                EVCharger evSensor = (EVCharger) sensor;
                evSensor.setType(json.getString("type"));
            }
            if (json.containsKey("voltage")) {
                EVCharger evSensor = (EVCharger) sensor;
                evSensor.setType(json.getString("voltage"));
            }
            if (json.containsKey("maxAmp")) {
                EVCharger evSensor = (EVCharger) sensor;
                evSensor.setMaxAmp(json.getInteger("maxAmp"));
            }

            // Persist the changes
            db.merge(sensor);

            // Commit transaction
            db.getTransaction().commit();

            // Return success response
            event.response().setStatusCode(200).end("Sensor updated successfully");
            
        } catch (Exception e) {
            // Rollback transaction if active
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            // Print error to console
            System.out.println("Error updating person: " + e.getMessage());
            
            // Return error response
            event.response().setStatusCode(500).end("Error updating person: " + e.getMessage());
        }
    }
    
}
