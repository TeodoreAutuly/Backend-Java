package fr.imta.smartgrid.server.PutHandlers;

import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.Person;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityManager;
import java.util.List;

public class PutPersonHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PutPersonHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Parse the request body correctly
            JsonObject json = event.body().asJsonObject();
            
            // Validate required fields
            if (!json.containsKey("first_name") || !json.containsKey("last_name") || !json.containsKey("grid")) {
                event.response().setStatusCode(400).end("Missing required fields: first_name, last_name, and grid are mandatory");
                return;
            }
            
            // Begin transaction
            db.getTransaction().begin();
            
            // Find the grid by ID
            Integer gridId = json.getInteger("grid");
            Grid grid = db.find(Grid.class, gridId);
            if (grid == null) {
                db.getTransaction().rollback();
                event.response().setStatusCode(404).end("Grid with ID " + gridId + " not found");
                return;
            }
            
            // Create new Person
            Person person = new Person();
            person.setFirstName(json.getString("first_name"));
            person.setLastName(json.getString("last_name"));
            person.setGrid(grid);
            
            // Persist the person to get an ID
            db.persist(person);
            
            // Handle owned sensors if provided
            if (json.containsKey("owned_sensors")) {
                JsonArray sensorArray = json.getJsonArray("owned_sensors");
                
                if (sensorArray != null) {
                    for (int i = 0; i < sensorArray.size(); i++) {
                        Object sensorIdObj = sensorArray.getValue(i);
                        Integer sensorId;
                        
                        // Handle different number formats
                        if (sensorIdObj instanceof Integer) {
                            sensorId = ((Integer) sensorIdObj).intValue();
                        } else if (sensorIdObj instanceof Integer) {
                            sensorId = (Integer) sensorIdObj;
                        } else {
                            try {
                                sensorId = Integer.parseInt(sensorIdObj.toString());
                            } catch (NumberFormatException e) {
                                continue; // Skip invalid sensor IDs
                            }
                        }
                        
                        Sensor sensor = db.find(Sensor.class, sensorId);
                        
                        if (sensor != null) {
                            // Add sensor to person's collection
                            List<Sensor> ownedSensors = person.getSensors();
                            if (ownedSensors == null) {
                                ownedSensors = new java.util.ArrayList<>();
                                person.setSensors(ownedSensors);
                            }
                            ownedSensors.add(sensor);
                        }
                    }
                }
            }
            
            // Merge the person with updated sensors
            db.merge(person);
            db.getTransaction().commit();
            
            // Return success response with the new person's ID
            event.response()
                .putHeader("content-type", "application/json")
                .end(new JsonObject().put("id", person.getId()).encode());
        } catch (Exception e) {
            // Rollback transaction if active
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            event.response().setStatusCode(500).end("Error creating person: " + e.getMessage());
        }
    }
}
