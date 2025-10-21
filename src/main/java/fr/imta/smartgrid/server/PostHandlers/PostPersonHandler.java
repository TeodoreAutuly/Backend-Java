package fr.imta.smartgrid.server.PostHandlers;

import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.Person;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;

public class PostPersonHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PostPersonHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Get the JSON body
            JsonObject json = event.body().asJsonObject();
            
            // Get the person ID from the request path parameter
            String idParam = event.pathParam("id");
            if (idParam == null) {
                event.response().setStatusCode(400).end("Missing person id");
                return;
            }
            
            Integer personId = Integer.parseInt(idParam);
            
            // Begin transaction
            db.getTransaction().begin();
            
            // Find the person
            Person person = db.find(Person.class, personId);
            if (person == null) {
                db.getTransaction().rollback();
                event.response().setStatusCode(404).end("Person not found with id: " + personId);
                return;
            }
            
            // Update the person with values from JSON if present
            if (json.containsKey("first_name")) {
                person.setFirstName(json.getString("first_name"));
            }
            
            if (json.containsKey("last_name")) {
                person.setLastName(json.getString("last_name"));
            }
            
            // Update sensors if present
            if (json.containsKey("owned_sensors")) {
                JsonArray sensorIds = json.getJsonArray("owned_sensors");
                
                // Clear existing sensors
                person.getSensors().clear();
                
                // Add each sensor from the array
                for (int i = 0; i < sensorIds.size(); i++) {
                    Integer sensorId = sensorIds.getInteger(i);
                    Sensor sensor = db.find(Sensor.class, sensorId);
                    if (sensor != null) {
                        person.getSensors().add(sensor);
                    }
                }
            }
            
            // Persist changes
            db.merge(person);
            db.getTransaction().commit();
            
            // Send successful response
            event.response().setStatusCode(200).end("Person updated successfully");
            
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
