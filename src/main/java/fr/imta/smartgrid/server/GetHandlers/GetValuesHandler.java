package fr.imta.smartgrid.server.GetHandlers;

import fr.imta.smartgrid.model.DataPoint;
import fr.imta.smartgrid.model.Measurement;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;

import java.util.List;

public class GetValuesHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GetValuesHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        
        // Get the sensor ID from the path parameter
        String id = event.pathParam("id");

        try {
            // Parse the measurement ID from the path
            Integer measurementId = Integer.parseInt(id);

            // Get query parameters for timestamp range
            String fromParam = event.request().getParam("from");
            String toParam = event.request().getParam("to");

            // Set default values if not specified
            // Set default values if not specified
            Long fromTimestamp = fromParam != null ? Long.valueOf(fromParam) : Long.valueOf("0");
            Long toTimestamp = toParam != null ? Long.valueOf(toParam) : Long.valueOf("2147483646");
            // Query the database for the measurement
            Measurement measurement = db.find(Measurement.class, measurementId);

            if (measurement == null) {
                // Measurement not found
                event.response().setStatusCode(404).end();
                return;
            }

            // Create response JSON
            JsonObject response = new JsonObject()
                .put("sensor_id", measurement.getSensor().getId())
                .put("measurement_id", measurement.getId());

            // Get the list of data points
            List<DataPoint> dataPoints = measurement.getDatapoints();

            // Convert values to JSON array
            JsonArray valuesArray = new JsonArray();
            for (DataPoint dataPoint : dataPoints) {
                long timestamp = dataPoint.getTimestamp();
                double value = dataPoint.getValue();

                // Check if the timestamp is within the specified range
                if (timestamp >= fromTimestamp && timestamp <= toTimestamp) {
                    JsonObject valueObject = new JsonObject()
                        .put("timestamp", timestamp)
                        .put("value", value);
                    valuesArray.add(valueObject);
                }
            }

            // Add values to the response
            response.put("values", valuesArray);
            
            // Send response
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
