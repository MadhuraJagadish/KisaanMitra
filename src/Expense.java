import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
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
public void saveExpense() {

    String query = "INSERT INTO expenses (cycle_id, description, amount) VALUES (?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            System.out.println("Database connection failed!");
            return;
        }

        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, cycleId);
        ps.setString(2, description);
        ps.setDouble(3, amount);

        ps.executeUpdate();

        System.out.println("Expense saved successfully!");

    }
    catch (SQLException e) {
        System.out.println("Error saving expense!");
        e.printStackTrace();
    }
}
public static double getTotalExpenses(int cycleId) {

    double total = 0;

    String query = "SELECT SUM(amount) FROM expenses WHERE cycle_id = ?";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            return 0;
        }

        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, cycleId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            total = rs.getDouble(1);
        }

    }
    catch (SQLException e) {
        System.out.println("Error calculating expenses!");
        e.printStackTrace();
    }

    return total;
}
}