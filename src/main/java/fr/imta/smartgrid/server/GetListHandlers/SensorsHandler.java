package fr.imta.smartgrid.server.GetListHandlers;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;
import java.util.List;

public class SensorsHandler implements Handler<RoutingContext> {
    EntityManager db;

    public SensorsHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        if (event.pathParam("kind") != null) {
            String kind = event.pathParam("kind");

            // Check if the kind is valid
            if (!kind.equals("SolarPanel") && !kind.equals("WindTurbine") && !kind.equals("EVCharger")) {
                event.json(new JsonArray());
                return;
            }
            try {
                // Start a transaction
                db.getTransaction().begin();
                
                // Query all sensors' IDs from the database
                List<Integer> sensorsIds = db.createQuery("SELECT s.id FROM " + kind + " s", Integer.class).getResultList();

                // Create a JSON array directly from the list of sensors' IDs
                JsonArray response = new JsonArray(sensorsIds);
                
                // Return the JSON array directly
                event.json(response);
                
                // Commit the transaction
                db.getTransaction().commit();
            } catch (Exception e) {
                // In case of an error, return an error response
                event.json(new JsonArray());
                return;
            }
        }
        try {
            // Start a transaction
            db.getTransaction().begin();
            
            // Query all sensors' IDs from the database
            List<Integer> sensorsIds = db.createQuery("SELECT s.id FROM Sensor s", Integer.class).getResultList();

            // Create a JSON array directly from the list of sensors' IDs
            JsonArray response = new JsonArray(sensorsIds);
            
            // Return the JSON array directly
            event.json(response);
            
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
