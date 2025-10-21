package fr.imta.smartgrid.server;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.persistence.config.TargetServer;

import fr.imta.smartgrid.server.GetHandlers.GetGridHandler;
import fr.imta.smartgrid.server.GetHandlers.GetPersonHandler;
import fr.imta.smartgrid.server.GetHandlers.GetSensorHandler;
import fr.imta.smartgrid.server.GetHandlers.GetMeasurementHandler;
import fr.imta.smartgrid.server.GetHandlers.GetValuesHandler;
import fr.imta.smartgrid.server.GetListHandlers.ConsumersHandler;
import fr.imta.smartgrid.server.GetListHandlers.GridsHandler;
import fr.imta.smartgrid.server.GetListHandlers.PersonsHandler;
import fr.imta.smartgrid.server.GetListHandlers.ProducersHandler;
import fr.imta.smartgrid.server.GetListHandlers.SensorsHandler;
import fr.imta.smartgrid.server.DeleteHandlers.DeletePersonHandler;
import fr.imta.smartgrid.server.PutHandlers.PutPersonHandler;
import fr.imta.smartgrid.server.PostHandlers.PostPersonHandler;
import fr.imta.smartgrid.server.PostHandlers.PostSensorHandler;
import fr.imta.smartgrid.server.PostHandlers.PostTurbineHandler;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;

import static org.eclipse.persistence.config.PersistenceUnitProperties.*;

public class VertxServer {
    private Vertx vertx;
    private EntityManager db; // database object

    public VertxServer() {
        this.vertx = Vertx.vertx();

        // setup database connexion
        Map<String, String> properties = new HashMap<>();

        properties.put(LOGGING_LEVEL, "FINE");
        properties.put(CONNECTION_POOL_MIN, "1");

        properties.put(TARGET_SERVER, TargetServer.None);

        var emf = Persistence.createEntityManagerFactory("smart-grid", properties);
        db = emf.createEntityManager();
    }

    public void start() {
        Router router = Router.router(vertx);

        // setup body handler
        router.route().handler(BodyHandler.create());

        // setup GET routes for showing list of objects
        router.get("/hello").handler(new ExampleHandler(this.db));
        router.get("/grids").handler(new GridsHandler(this.db));
        router.get("/persons").handler(new PersonsHandler(this.db));
        router.get("/sensors").handler(new SensorsHandler(this.db));
        router.get("/sensors/:kind").handler(new SensorsHandler(this.db));
        router.get("/consumers").handler(new ConsumersHandler(this.db));
        router.get("/producers").handler(new ProducersHandler(this.db));

        // setup GET routes for showing single object
        router.get("/grid/:id").handler(new GetGridHandler(this.db));
        router.get("/grid/:id/production").handler(new GetGridHandler(this.db));
        router.get("/grid/:id/consumption").handler(new GetGridHandler(this.db));
        router.get("/measurement/:id").handler(new GetMeasurementHandler(this.db));
        router.get("/measurement/:id/values").handler(new GetValuesHandler(this.db));
        router.get("/sensor/:id").handler(new GetSensorHandler(this.db));
        router.get("/person/:id").handler(new GetPersonHandler(this.db));

        // setup POST routes for creating objects
        router.post("/person/:id").handler(new PostPersonHandler(this.db));
        router.post("/sensor/:id").handler(new PostSensorHandler(this.db));
        router.post("/ingress/windturbine").handler(new PostTurbineHandler(this.db));

        // setup PUT routes for adding person to grid
        router.put("/person/").handler(new PutPersonHandler(this.db));

        // setup DELETE routes for deleting objects
        router.delete("/person/:id").handler(new DeletePersonHandler(this.db));
        
        // start the server
        vertx.createHttpServer().requestHandler(router).listen(8080);
    }

    public static void main(String[] args) {
        new VertxServer().start();
    }
}
