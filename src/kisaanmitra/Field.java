
package kisanmitra;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Field {

    private int fieldId;
    private int farmId;
    private String fieldName;
    private double area;

    private ArrayList<CropCycle> cropCycles;

    // Constructor
    public Field(int farmId, String fieldName, double area) {

        if (farmId < 0) {
            throw new IllegalArgumentException("Invalid farm ID");
        }

        if (fieldName == null || fieldName.trim().isEmpty()) {
            throw new IllegalArgumentException("Field name cannot be empty");
        }

        if (area <= 0 || Double.isNaN(area) || Double.isInfinite(area)) {
            throw new IllegalArgumentException("Field area must be greater than zero");
        }

        this.fieldId = 0;
        this.farmId = farmId;
        this.fieldName = fieldName.trim();
        this.area = area;
        this.cropCycles = new ArrayList<>();
    }

    // Getters
    public int getFieldId() {
        return fieldId;
    }

    public int getFarmId() {
        return farmId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public double getArea() {
        return area;
    }

    public ArrayList<CropCycle> getCropCycles() {
        return new ArrayList<>(cropCycles);
    }

    // Add crop cycle
    public void addCropCycle(CropCycle cropCycle) {

        if (cropCycle == null) {
            throw new IllegalArgumentException("Crop cycle cannot be null");
        }

        if (cropCycle.getFieldId() != fieldId) {
            throw new IllegalArgumentException(
                "Crop cycle belongs to a different field"
            );
        }

        cropCycles.add(cropCycle);
    }

    // Save field into MySQL
    public void saveField(Connection con) throws SQLException {

        if (con == null) {
            throw new IllegalArgumentException("Database connection cannot be null");
        }

        if (farmId <= 0) {
            throw new IllegalStateException(
                "Save the farm before saving its field"
            );
        }

        if (fieldId != 0) {
            throw new IllegalStateException("Field is already saved");
        }

        String sql = "INSERT INTO fields "
                   + "(farm_id, field_name, area) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, farmId);
            ps.setString(2, fieldName);
            ps.setDouble(3, area);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    fieldId = rs.getInt(1);
                } else {
                    throw new SQLException("Field ID was not generated");
                }
            }
        }
    }

    // Retrieve and display fields belonging to a farm
    public static void displayFieldsByFarmId(Connection con, int farmId)
            throws SQLException {

        String query = "SELECT * FROM fields WHERE farm_id = ?";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, farmId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== FIELDS OF FARM "
                        + farmId + " ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("Field ID: "
                            + rs.getInt("field_id"));

                    System.out.println("Farm ID: "
                            + rs.getInt("farm_id"));

                    System.out.println("Field Name: "
                            + rs.getString("field_name"));

                    System.out.println("Area: "
                            + rs.getDouble("area") + " acres");

                    System.out.println("---------------------------");
                }

                if (!found) {
                    System.out.println("No fields found for this farm.");
                }
            }
        }
    }

    // Display field details
    public void displayFieldDetails() {

        System.out.println("\nField ID: " + fieldId);
        System.out.println("Farm ID: " + farmId);
        System.out.println("Field Name: " + fieldName);
        System.out.println("Area: " + area + " acres");

        System.out.println("\nCrop Cycles:");

        if (cropCycles.isEmpty()) {
            System.out.println("No crop cycles added yet.");
        } else {
            for (CropCycle cycle : cropCycles) {
                cycle.displayCropDetails();
            }
        }
    }
}
