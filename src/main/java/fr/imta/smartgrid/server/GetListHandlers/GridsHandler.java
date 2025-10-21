package fr.imta.smartgrid.server.GetListHandlers;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;
import java.util.List;

public class GridsHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GridsHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Start a transaction
            db.getTransaction().begin();
            
            // Query all grid IDs from the database
            List<Integer> gridIds = db.createQuery("SELECT g.id FROM Grid g", Integer.class).getResultList();

            // Create a JSON array directly from the list of grid IDs
            JsonArray response = new JsonArray(gridIds);
            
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
                .end("Error retrieving grid IDs: " + e.getMessage());
        }
    }
    
}
