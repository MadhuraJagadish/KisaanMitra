
package kisanmitra;

import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CropCycle {

    private int cycleId;
    private int fieldId;
    private Crop crop;

    public CropCycle(int fieldId, Crop crop) {

        if (fieldId < 0) {
            throw new IllegalArgumentException(
                    "Field ID cannot be negative");
        }

        if (crop == null) {
            throw new IllegalArgumentException(
                    "Crop cannot be null");
        }

        this.cycleId = 0;
        this.fieldId = fieldId;
        this.crop = crop;
    }

    public int getCycleId() {
        return cycleId;
    }

    public void setCycleId(int cycleId) {
        if (cycleId < 0) {
            throw new IllegalArgumentException(
                    "Cycle ID cannot be negative");
        }
        this.cycleId = cycleId;
    }

    public int getFieldId() {
        return fieldId;
    }

    public Crop getCrop() {
        return crop;
    }

    public LocalDate getSowingDate() {
        return crop.getSowingDate();
    }

    public String getCropName() {
        return crop.getCropName();
    }

    public String getCropType() {

        if (crop instanceof Vegetable) {
            return "Vegetable";

        } else if (crop instanceof Cereal) {
            return "Cereal";

        } else if (crop instanceof Fruit) {
            return "Fruit";
        }

        return "Unknown";
    }

    // Save crop cycle into MySQL
    public void saveCropCycle(Connection con) throws SQLException {

        if (con == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null");
        }

        if (fieldId <= 0) {
            throw new IllegalStateException(
                    "Save the field before saving its crop cycle");
        }

        if (cycleId != 0) {
            throw new IllegalStateException(
                    "Crop cycle is already saved");
        }

        String sql = "INSERT INTO crop_cycles "
                + "(field_id, crop_name, crop_type, sowing_date) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, fieldId);
            ps.setString(2, getCropName());
            ps.setString(3, getCropType());
            ps.setDate(4,
                    java.sql.Date.valueOf(getSowingDate()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    cycleId = rs.getInt(1);
                } else {
                    throw new SQLException(
                            "Failed to retrieve generated crop cycle ID");
                }
            }
        }
    }

    // Retrieve crop cycles belonging to a particular field
    public static void displayCropCyclesByFieldId(
            Connection con, int fieldId) throws SQLException {

        String sql = "SELECT * FROM crop_cycles WHERE field_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, fieldId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== CROP CYCLES OF FIELD "
                        + fieldId + " ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("Crop Cycle ID: "
                            + rs.getInt("cycle_id"));

                    System.out.println("Field ID: "
                            + rs.getInt("field_id"));

                    System.out.println("Crop Name: "
                            + rs.getString("crop_name"));

                    System.out.println("Crop Type: "
                            + rs.getString("crop_type"));

                    System.out.println("Sowing Date: "
                            + rs.getDate("sowing_date"));

                    System.out.println("---------------------------");
                }

                if (!found) {
                    System.out.println(
                            "No crop cycles found for this field.");
                }
            }
        }
    }

    // Display crop details
    public void displayCropDetails() {

        System.out.println("Crop Cycle ID: " + cycleId);
        System.out.println("Field ID: " + fieldId);

        crop.displayCropDetails();

        System.out.println("Crop Type: " + getCropType());
    }
}
