
package kisanmitra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {

    // Calculate total income for a crop cycle
    public double calculateTotalIncome(int cycleId) {

        double totalIncome = 0;

        if (cycleId <= 0) {
            System.out.println("Invalid crop cycle ID!");
            return 0;
        }

        String query = "SELECT SUM(quantity * price_per_kg) FROM harvests WHERE cycle_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return 0;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, cycleId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        totalIncome = rs.getDouble(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating income!");
            e.printStackTrace();
        }

        return totalIncome;
    }

    // Calculate total expenses for a crop cycle
    public double calculateTotalExpenses(int cycleId) {
        return Expense.getTotalExpenses(cycleId);
    }

    // Calculate profit or loss
    public double calculateProfitOrLoss(int cycleId) {

        double income = calculateTotalIncome(cycleId);
        double expenses = calculateTotalExpenses(cycleId);

        return income - expenses;
    }

    // Display financial report
    public void displayReport(int cycleId) {

        if (cycleId <= 0) {
            System.out.println("Invalid crop cycle ID!");
            return;
        }

        double income = calculateTotalIncome(cycleId);
        double expenses = calculateTotalExpenses(cycleId);
        double profit = income - expenses;

        System.out.println("\n========== FINANCIAL REPORT ==========");
        System.out.println("Crop Cycle ID : " + cycleId);
        System.out.printf("Total Income  : Rs. %.2f%n", income);
        System.out.printf("Total Expenses: Rs. %.2f%n", expenses);

        if (profit > 0) {
            System.out.printf("Profit        : Rs. %.2f%n", profit);
        } else if (profit < 0) {
            System.out.printf("Loss          : Rs. %.2f%n", Math.abs(profit));
        } else {
            System.out.println("No Profit, No Loss");
        }

        System.out.println("======================================");
    }
}
