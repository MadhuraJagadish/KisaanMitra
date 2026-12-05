
package kisanmitra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Expense {

    private int expenseId;
    private int cycleId;
    private String description;
    private double amount;

    // Default constructor
    public Expense() {
    }

    // Parameterized constructor
    public Expense(int expenseId, int cycleId, String description, double amount) {
        this.expenseId = expenseId;
        this.cycleId = cycleId;
        this.description = description;
        this.amount = amount;
    }

    // Getters
    public int getExpenseId() {
        return expenseId;
    }

    public int getCycleId() {
        return cycleId;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    // Setters
    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public void setCycleId(int cycleId) {
        this.cycleId = cycleId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    // Save expense into database
    public void saveExpense() {

        String query = "INSERT INTO expenses (cycle_id, description, amount) VALUES (?, ?, ?)";

        // Validate expense details
        if (cycleId <= 0 || description == null ||
            description.trim().isEmpty() || amount <= 0 ||
            !Double.isFinite(amount)) {

            System.out.println("Invalid expense details!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, cycleId);
                ps.setString(2, description.trim());
                ps.setDouble(3, amount);

                ps.executeUpdate();

                System.out.println("Expense saved successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving expense!");
            e.printStackTrace();
        }
    }

    // Calculate total expenses for a crop cycle
    public static double getTotalExpenses(int cycleId) {

        double total = 0;

        if (cycleId <= 0) {
            System.out.println("Invalid crop cycle ID!");
            return 0;
        }

        String query = "SELECT SUM(amount) FROM expenses WHERE cycle_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return 0;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, cycleId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        total = rs.getDouble(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating expenses!");
            e.printStackTrace();
        }

        return total;
    }
}
