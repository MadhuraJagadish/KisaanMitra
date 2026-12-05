
package kisanmitra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Harvest {

    private int harvestId;
    private int cycleId;
    private double quantity;
    private double pricePerKg;

    // Default constructor
    public Harvest() {
    }

    // Parameterized constructor
    public Harvest(int harvestId, int cycleId, double quantity, double pricePerKg) {
        this.harvestId = harvestId;
        this.cycleId = cycleId;
        this.quantity = quantity;
        this.pricePerKg = pricePerKg;
    }

    // Getters
    public int getHarvestId() {
        return harvestId;
    }

    public int getCycleId() {
        return cycleId;
    }

    public double getQuantity() {
        return quantity;
    }

    public double getPricePerKg() {
        return pricePerKg;
    }

    // Setters
    public void setHarvestId(int harvestId) {
        this.harvestId = harvestId;
    }

    public void setCycleId(int cycleId) {
        this.cycleId = cycleId;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public void setPricePerKg(double pricePerKg) {
        this.pricePerKg = pricePerKg;
    }

    // Calculate total income
    public double calculateIncome() {
        return quantity * pricePerKg;
    }

    // Save harvest details into database
    public void saveHarvest() {

        String query = "INSERT INTO harvests (cycle_id, quantity, price_per_kg) VALUES (?, ?, ?)";

        // Validate harvest details
        if (cycleId <= 0 || quantity <= 0 || pricePerKg <= 0 ||
            !Double.isFinite(quantity) || !Double.isFinite(pricePerKg)) {

            System.out.println("Invalid harvest details!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, cycleId);
                ps.setDouble(2, quantity);
                ps.setDouble(3, pricePerKg);

                ps.executeUpdate();

                System.out.println("Harvest saved successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving harvest!");
            e.printStackTrace();
        }
    }
}
