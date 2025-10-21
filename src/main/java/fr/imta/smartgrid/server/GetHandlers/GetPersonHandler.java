package fr.imta.smartgrid.server.GetHandlers;

import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.Person;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;
import java.util.List;

public class GetPersonHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GetPersonHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        // Extract the Person ID from the request path parameter
        String idStr = event.pathParam("id");
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            event.response().setStatusCode(400).end("Invalid ID format");
            return;
        }

        try {
            // Find the person by ID
            Person person = db.find(Person.class, id);

            // If person not found, return 404
            if (person == null) {
                event.response().setStatusCode(404).end("Person not found");
                return;
            }

            // Create JSON structure
            io.vertx.core.json.JsonObject personJson = new io.vertx.core.json.JsonObject();
            personJson.put("id", person.getId());
            personJson.put("first_name", person.getFirstName());
            personJson.put("last_name", person.getLastName());

            // Add grid ID if the person has a grid
            Grid grid = person.getGrid();
            if (grid != null) {
                personJson.put("grid", grid.getId());
            }

            // Add owned sensors as an array of sensor IDs
            JsonArray sensorsArray = new JsonArray();
            List<Sensor> sensors = person.getSensors();
            if (sensors != null) {
                for (Sensor sensor : sensors) {
                    sensorsArray.add(sensor.getId());
                }
            }
            personJson.put("owned_sensors", sensorsArray);

            // Return the JSON response
            event.json(personJson);
        } catch (Exception e) {
            event.response().setStatusCode(500).end("Internal server error: " + e.getMessage());
        }
    }
    
}
