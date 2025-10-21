package fr.imta.smartgrid.server.GetListHandlers;

import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonArray;
import jakarta.persistence.EntityManager;
import java.util.List;

public class PersonsHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PersonsHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Start a transaction
            db.getTransaction().begin();
            
            // Query all persons' IDs from the database
            List<Integer> personsIds = db.createQuery("SELECT p.id FROM Person p", Integer.class).getResultList();

            // Create a JSON array directly from the list of persons' IDs
            JsonArray response = new JsonArray(personsIds);
            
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
