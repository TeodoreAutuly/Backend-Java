package fr.imta.smartgrid.server.GetHandlers;

import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityManager;

public class GetProducerHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GetProducerHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        
        // Get the sensor ID from the path parameter
        String id = event.pathParam("id");

        try {
            Integer sensorId = Integer.parseInt(id);
            
            // Query the database for the sensor with the given ID
            Sensor sensor = db.find(Sensor.class, sensorId);
            
            if (sensor == null) {
                // Sensor not found
                event.response().setStatusCode(404);
                return;
            }
            
            // Create JSON response
            JsonObject response = sensor.toJSON();
            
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
