import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {

    public double calculateTotalIncome(int cycleId) {

        double totalIncome = 0;

        String query = "SELECT SUM(quantity * price_per_kg) FROM harvests WHERE cycle_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return 0;
            }

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, cycleId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                totalIncome = rs.getDouble(1);
            }

        }
        catch (SQLException e) {
            System.out.println("Error calculating income!");
            e.printStackTrace();
        }

        return totalIncome;
    }

    public double calculateTotalExpenses(int cycleId) {
        return Expense.getTotalExpenses(cycleId);
    }

    public double calculateProfitOrLoss(int cycleId) {

        double income = calculateTotalIncome(cycleId);
        double expenses = calculateTotalExpenses(cycleId);

        return income - expenses;
    }

    public void displayReport(int cycleId) {

        double income = calculateTotalIncome(cycleId);
        double expenses = calculateTotalExpenses(cycleId);
        double profit = calculateProfitOrLoss(cycleId);

        System.out.println("\n========== FINANCIAL REPORT ==========");
        System.out.println("Crop Cycle ID : " + cycleId);
        System.out.println("Total Income  : Rs. " + income);
        System.out.println("Total Expenses: Rs. " + expenses);

        if (profit > 0) {
            System.out.println("Profit        : Rs. " + profit);
        }
        else if (profit < 0) {
            System.out.println("Loss          : Rs. " + Math.abs(profit));
        }
        else {
            System.out.println("No Profit, No Loss");
        }

        System.out.println("======================================");
    }
}