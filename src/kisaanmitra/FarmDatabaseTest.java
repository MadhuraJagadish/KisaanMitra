
package kisanmitra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.io.Console;
import java.util.Arrays;

public class FarmDatabaseTest {

    public static void main(String[] args) {

        String url = "jdbc:mysql://127.0.0.1:3306/KisanMitra";
        String username = "root";

        Console console = System.console();

        if (console == null) {
            System.out.println("Please run using the VS Code terminal.");
            return;
        }

        char[] password = console.readPassword("Enter MySQL password: ");

        try (Connection con = DriverManager.getConnection(
                url, username, new String(password))) {

            System.out.println("Database connected successfully!");

            // 1. Create and save Farm
            Farm farm = new Farm("Ramesh", "Green Farm");
            farm.saveFarm(con);

            System.out.println("Farm saved! Farm ID: " + farm.getFarmId());

            // 2. Create and save Field with valid area
            Field field = new Field(
                    farm.getFarmId(), "Field 1", 2.5
            );

            field.saveField(con);

            System.out.println("Field saved! Field ID: " + field.getFieldId());

            // 3. Create Vegetable Crop with future sowing date (testing)
            Crop crop = CropFactory.createCrop(
                    "Vegetable", "Tomato", LocalDate.now()
            );

            // 4. Create and save CropCycle
            CropCycle cycle = new CropCycle(
                    field.getFieldId(), crop
            );

            cycle.saveCropCycle(con);

            System.out.println("Crop cycle saved! Cycle ID: "
                    + cycle.getCycleId());

            // 5. Add objects to their collections
            field.addCropCycle(cycle);
            farm.addField(field);

            // 6. Display complete details
            farm.displayFarmDetails();

            System.out.println("\nAll records saved successfully!");

            // 7. Retrieve all farms
            Farm.displayAllFarms(con);

            // 8. Retrieve fields belonging to this farm
            Field.displayFieldsByFarmId(con, farm.getFarmId());

            // 9. Retrieve crop cycles belonging to this field
            CropCycle.displayCropCyclesByFieldId(
                    con, field.getFieldId()
            );

        } catch (SQLException e) {
            System.out.println("Database operation failed!");
            e.printStackTrace();

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Invalid operation: " + e.getMessage());

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
