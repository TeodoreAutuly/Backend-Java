package fr.imta.smartgrid.server.DeleteHandlers;

import fr.imta.smartgrid.model.Person;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

public class DeletePersonHandler implements Handler<RoutingContext> {
    EntityManager db;

    public DeletePersonHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Extract the person ID from the request path parameter
            String idParam = event.pathParam("id");
            Integer id = Integer.parseInt(idParam);
            
            // Begin transaction
            db.getTransaction().begin();
            
            // Find the person by ID
            Person person = db.find(Person.class, id);
            
            // Check if the person exists
            if (person == null) {
                // Person not found, return 404
                event.response().setStatusCode(404).end("Person not found");
                return;
            }
            
            // Delete the person
            db.remove(person);
            
            // Commit the transaction
            db.getTransaction().commit();
            
            // Return success response
            event.response()
                .setStatusCode(200)
                .end("Person deleted successfully");
            
        } catch (NumberFormatException e) {
            // Invalid ID format
            event.response()
                .setStatusCode(400)
                .end("Invalid person ID format");
        } catch (Exception e) {
            // Handle any other errors
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            event.response().setStatusCode(500).end("Internal server error: " + e.getMessage());
        }
    }
}