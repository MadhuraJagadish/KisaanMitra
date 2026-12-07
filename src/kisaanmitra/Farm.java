
package kisanmitra;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Farm {

    private int farmId;
    private String farmerName;
    private String farmName;

    private ArrayList<Field> fields;

    // Constructor
    public Farm(String farmerName, String farmName) {

        if (farmerName == null || farmerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Farmer name cannot be empty");
        }

        if (farmName == null || farmName.trim().isEmpty()) {
            throw new IllegalArgumentException("Farm name cannot be empty");
        }

        this.farmId = 0;
        this.farmerName = farmerName.trim();
        this.farmName = farmName.trim();
        this.fields = new ArrayList<>();
    }

    // Getters
    public int getFarmId() {
        return farmId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public String getFarmName() {
        return farmName;
    }

    public ArrayList<Field> getFields() {
        return new ArrayList<>(fields);
    }

    // Add field to farm
    public void addField(Field field) {

        if (field == null) {
            throw new IllegalArgumentException("Field cannot be null");
        }

        fields.add(field);
    }

    // Save farm into MySQL
    public void saveFarm(Connection con) throws SQLException {

        if (con == null) {
            throw new IllegalArgumentException("Database connection cannot be null");
        }

        if (farmId != 0) {
            throw new IllegalStateException("Farm is already saved");
        }

        String sql = "INSERT INTO farms "
                   + "(farmer_name, farm_name) VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, farmerName);
            ps.setString(2, farmName);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    farmId = rs.getInt(1);
                } else {
                    throw new SQLException("Farm ID was not generated");
                }
            }
        }
    }

    // Retrieve and display all farms from MySQL
    public static void displayAllFarms(Connection con) throws SQLException {

        String query = "SELECT * FROM farms";

        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== ALL FARMS ==========");

            while (rs.next()) {
                System.out.println("Farm ID: " + rs.getInt("farm_id"));
                System.out.println("Farmer Name: " + rs.getString("farmer_name"));
                System.out.println("Farm Name: " + rs.getString("farm_name"));
                System.out.println("---------------------------");
            }
        }
    }

    // Display farm details
    public void displayFarmDetails() {

        System.out.println("\n========== FARM DETAILS ==========");

        System.out.println("Farm ID: " + farmId);
        System.out.println("Farmer Name: " + farmerName);
        System.out.println("Farm Name: " + farmName);

        System.out.println("\n========== FIELD DETAILS ==========");

        if (fields.isEmpty()) {
            System.out.println("No fields added yet.");
        } else {
            for (Field field : fields) {
                field.displayFieldDetails();
            }
        }
    }
}
