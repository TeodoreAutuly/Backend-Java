package fr.imta.smartgrid.server.GetHandlers;

import fr.imta.smartgrid.model.Grid;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;

public class GetGridHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GetGridHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Extract the Grid ID from the request path parameter
            String idStr = event.pathParam("id");
            Integer id = Integer.parseInt(idStr);

            // Find the grid in the database
            Grid grid = db.find(Grid.class, id);

            // If grid not found, return 404
            if (grid == null) {
                event.response().setStatusCode(404).end("Grid not found");
                return;
            }

            // Build JSON response
            JsonArray usersArray = new JsonArray();
            if (grid.getPersons() != null) {
                grid.getPersons().forEach(user -> usersArray.add(user.getId()));
            }

            JsonArray sensorsArray = new JsonArray();
            if (grid.getSensors() != null) {
                grid.getSensors().forEach(sensor -> sensorsArray.add(sensor.getId()));
            }

            // Create response JSON with grid details
            io.vertx.core.json.JsonObject response = new io.vertx.core.json.JsonObject()
                .put("id", grid.getId())
                .put("name", grid.getName())
                .put("description", grid.getDescription())
                .put("users", usersArray)
                .put("sensors", sensorsArray);
            
            // Return the grid details as JSON
            event.json(response);
        } catch (NumberFormatException e) {
            event.response().setStatusCode(400).end("Invalid ID format");
            return;
        } catch (Exception e) {
            event.response().setStatusCode(500).end("Internal server error: " + e.getMessage());
        }
    }
    
}
