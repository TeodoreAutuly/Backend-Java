package fr.imta.smartgrid.server.GetHandlers;

import fr.imta.smartgrid.model.Measurement;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityManager;

public class GetMeasurementHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GetMeasurementHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        
        // Get the sensor ID from the path parameter
        String id = event.pathParam("id");

        try {
            // Parse the measurement ID
            int measurementId = Integer.parseInt(id);

            // Query the database for the measurement with the given ID
            Measurement measurement = db.find(Measurement.class, measurementId);

            if (measurement == null) {
                // Measurement not found
                event.response().setStatusCode(404).end();
                return;
            }

            // Create JSON response
            JsonObject response = new JsonObject()
                .put("id", measurement.getId())
                .put("sensor", measurement.getSensor().getId())
                .put("name", measurement.getName())                
                .put("unit", measurement.getUnit());

            // Send the response
            event.json(response);
        } catch (NumberFormatException e) {
            // Invalid ID format
            event.response().setStatusCode(400);
        } catch (Exception e) {
            // Server error
            event.response().setStatusCode(500);
        }
    }
}
