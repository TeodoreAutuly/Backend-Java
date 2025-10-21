package fr.imta.smartgrid.server.GetListHandlers;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityManager;
import java.util.List;

import fr.imta.smartgrid.model.Consumer;

public class ConsumersHandler implements Handler<RoutingContext> {
    EntityManager db;

    public ConsumersHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        // Begin a transaction
        db.getTransaction().begin();

        try {
            // Query for all consumers
            List<Consumer> consumers = db.createQuery(
                    "SELECT c FROM Consumer c", Consumer.class)
                    .getResultList();

            // Create a JSON array to hold the consumers
            JsonArray result = new JsonArray();

            // Process each producer
            for (Consumer consumer : consumers) {

                // Create JSON response
                JsonObject response = consumer.toJSON();

                // Add JSON object to the result array
                result.add(response);
            }
            // Send response
            event.json(result);

            // Commit the transaction
            db.getTransaction().commit();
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
