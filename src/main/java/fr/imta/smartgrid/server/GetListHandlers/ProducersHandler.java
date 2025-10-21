package fr.imta.smartgrid.server.GetListHandlers;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;
import fr.imta.smartgrid.model.Producer;
import fr.imta.smartgrid.model.Measurement;
import fr.imta.smartgrid.model.Person;
import fr.imta.smartgrid.model.SolarPanel;
import fr.imta.smartgrid.model.WindTurbine;
import java.util.List;

public class ProducersHandler implements Handler<RoutingContext> {
    EntityManager db;

    public ProducersHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        // Begin a transaction
        db.getTransaction().begin();

        try {
            // Query for all producers
            List<Producer> producers = db.createQuery(
                    "SELECT p FROM Producer p", Producer.class)
                    .getResultList();

            // Create a JSON array to hold the producers
            JsonArray result = new JsonArray();

            // Process each producer
            for (Producer producer : producers) {
                // Create a producer JSON object with the common fields
                io.vertx.core.json.JsonObject producerJson = new io.vertx.core.json.JsonObject()
                        .put("id", producer.getId())
                        .put("name", producer.getName())
                        .put("description", producer.getDescription())
                        .put("kind", producer.getClass().getSimpleName())
                        .put("grid", producer.getGrid().getId());

                // Add available measurements
                JsonArray measurementsArray = new JsonArray();
                for (Measurement measurement : producer.getMeasurements()) {
                    measurementsArray.add(measurement.getId());
                }
                producerJson.put("available_measurements", measurementsArray);

                // Add owners
                JsonArray ownersArray = new JsonArray();
                for (Person owner : producer.getOwners()) {
                    ownersArray.add(owner.getId());
                }
                producerJson.put("owners", ownersArray);

                // Add type-specific fields
                if (producer instanceof SolarPanel) {
                    SolarPanel solarPanel = (SolarPanel) producer;
                    producerJson.put("power_source", "solar");
                    producerJson.put("efficiency", solarPanel.getEfficiency());
                } else if (producer instanceof WindTurbine) {
                    WindTurbine windTurbine = (WindTurbine) producer;
                    producerJson.put("power_source", "wind");
                    producerJson.put("height", windTurbine.getHeight());
                    producerJson.put("blade_length", windTurbine.getBladeLength());
                }

                result.add(producerJson);
            }

            // Commit the transaction
            db.getTransaction().commit();

            // Send response
            event.json(result);

        } catch (Exception e) {
            // If an error occurs, rollback the transaction
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            
            // Send error response
            event.response()
                 .setStatusCode(500)
                 .end("Error retrieving person IDs: " + e.getMessage());
        }
    }
    
}
