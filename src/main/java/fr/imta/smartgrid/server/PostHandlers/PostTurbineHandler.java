package fr.imta.smartgrid.server.PostHandlers;

import fr.imta.smartgrid.model.Sensor;

import fr.imta.smartgrid.model.DataPoint;
import fr.imta.smartgrid.model.Measurement;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityManager;

public class PostTurbineHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PostTurbineHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        try {
            // Get the JSON body
            JsonObject json = event.body().asJsonObject();
            
            // Extract data from JSON
            Integer turbineId = json.getInteger("windturbine");
            if (turbineId == null) {
                event.response().setStatusCode(500).end("Missing turbine ID");
                return;
            }

            Long timestamp = json.getLong("timestamp");
            if (timestamp == null) {
                event.response().setStatusCode(500).end("Missing timestamp");
                return;
            }

            JsonObject data = json.getJsonObject("data");
            if (data == null) {
                event.response().setStatusCode(500).end("Missing data");
                return;
            }

            Double speed = data.getDouble("speed");
            Double power = data.getDouble("power");
            if (speed == null || power == null) {
                event.response().setStatusCode(500).end("Missing speed or power data");
                return;
            }

            // Find the turbine in the database
            Sensor turbine = db.find(Sensor.class, turbineId);
            if (turbine == null) {
                event.response().setStatusCode(404).end("Wind turbine with ID " + turbineId + " not found");
                return;
            }

            // Calculate energy produced (power in watts * time in hours)
            Double energyProduced = power * (60.0);  // Energy in watt-hours

            // Begin transaction
            db.getTransaction().begin();

            // Create Measurement and DataPoint objects for speed
            Measurement speedMeasurement = turbine.getMeasurements().stream()
                .filter(m -> m.getName().equals("speed"))
                .findFirst()
                .orElse(new Measurement());
            DataPoint speedDataPoint = new DataPoint();
            speedDataPoint.setTimestamp(timestamp);
            speedDataPoint.setValue(speed);
            speedDataPoint.setMeasurement(speedMeasurement);

            // Create Measurement and DataPoint objects for power
            Measurement powerMeasurement = turbine.getMeasurements().stream()
                .filter(m -> m.getName().equals("power"))
                .findFirst()
                .orElse(new Measurement());
            DataPoint powerDataPoint = new DataPoint();
            powerDataPoint.setTimestamp(timestamp);
            powerDataPoint.setValue(power);
            powerDataPoint.setMeasurement(powerMeasurement);

            // Update total energy produced
            Measurement totalEnergyProduced = turbine.getMeasurements().stream()
                .filter(m -> m.getName().equals("total_energy_produced"))
                .findFirst()
                .orElse(new Measurement());
            Double currentTotal = totalEnergyProduced.getDatapoints().isEmpty() ? 0.0 : 
                                  totalEnergyProduced.getDatapoints().get(totalEnergyProduced.getDatapoints().size() - 1).getValue();

            // Create DataPoint for total energy produced
            DataPoint energyDataPoint = new DataPoint();
            energyDataPoint.setTimestamp(timestamp);
            energyDataPoint.setValue(currentTotal + energyProduced);
            energyDataPoint.setMeasurement(totalEnergyProduced);

            // Persist changes
            db.persist(speedMeasurement);
            db.persist(speedDataPoint);
            db.persist(powerMeasurement);
            db.persist(powerDataPoint);
            db.persist(energyDataPoint);
            db.getTransaction().commit();

            // Clear the transaction
            db.clear();

            // Return success response
            JsonObject response = new JsonObject().put("status", "success");
            event.json(response);
            
        } catch (Exception e) {
            // Rollback transaction if active
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            // Print error to console
            System.out.println("Error updating person: " + e.getMessage());
            
            // Return error response
            event.response().setStatusCode(500).end("Error updating person: " + e.getMessage());
        }
    }
    
}
